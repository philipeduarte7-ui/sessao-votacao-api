# API de Sessão de Votação

API REST para gerenciamento de pautas e sessões de votação em assembleias cooperativas.

## Arquitetura

Este projeto foi desenvolvido seguindo os princípios de:

- **Arquitetura Hexagonal (Ports & Adapters)**: Separação clara entre domínio, aplicação e infraestrutura
- **SOLID**: Aplicação dos cinco princípios de design orientado a objetos
- **Clean Code**: Código limpo, legível e manutenível
- **Clean Architecture**: Separação de responsabilidades em camadas

## Estrutura do Projeto

```
src/main/java/br/com/sicredi/votacao/sessao_votacao_api/
├── domain/                    # Camada de Domínio (Núcleo)
│   ├── model/                # Entidades de domínio
│   └── exception/            # Exceções de domínio
├── application/              # Camada de Aplicação
│   ├── port/
│   │   ├── in/              # Ports de entrada (Use Cases)
│   │   └── out/             # Ports de saída (Repositories, External Services)
│   ├── service/             # Implementação dos Use Cases
│   └── dto/                 # Data Transfer Objects
└── infrastructure/          # Camada de Infraestrutura (Adaptadores)
    ├── persistence/         # Adaptadores de persistência (JPA)
    ├── external/            # Adaptadores de serviços externos (Feign)
    ├── messaging/           # Adaptadores de mensageria (RabbitMQ)
    ├── web/                 # Adaptadores de entrada (Controllers REST)
    └── config/              # Configurações
```

## Funcionalidades

### 1. Cadastrar Pauta
**POST** `/api/v1/pautas`

```json
{
  "titulo": "Pauta de exemplo",
  "descricao": "Descrição da pauta"
}
```

**Resposta:**
```json
{
  "id": "uuid-da-pauta"
}
```

### 2. Abrir Sessão de Votação
**POST** `/api/v1/sessoes`

```json
{
  "pautaId": "uuid-da-pauta",
  "duracaoMinutos": 5
}
```

**Nota:** Se `duracaoMinutos` não for informado, o padrão é 1 minuto.

**Resposta:**
```json
{
  "id": "uuid-da-sessao"
}
```

### 3. Registrar Voto
**POST** `/api/v1/votos`

```json
{
  "sessaoVotacaoId": "uuid-da-sessao",
  "cpfAssociado": "12345678901",
  "tipoVoto": "SIM"
}
```

**Tipos de voto:** `SIM` ou `NAO`

### 4. Consultar Resultado
**GET** `/api/v1/resultados/pautas/{pautaId}`

**Resposta:**
```json
{
  "pautaId": "uuid-da-pauta",
  "sessaoVotacaoId": "uuid-da-sessao",
  "totalVotos": 10,
  "votosSim": 6,
  "votosNao": 4,
  "resultado": "APROVADA"
}
```

**Possíveis resultados:** `APROVADA`, `REJEITADA`, `EMPATE`

## Requisitos

- Java 17+
- Maven 3.6+
- Docker e Docker Compose (opcional, para PostgreSQL e RabbitMQ)

## Configuração e Execução

### Opção 1: Executar com H2 (Desenvolvimento - Sem dependências externas)

A aplicação está configurada para usar **H2 em memória** por padrão (perfil `dev`). Isso permite rodar a aplicação sem precisar configurar PostgreSQL ou RabbitMQ.

```bash
mvn spring-boot:run
```

A aplicação estará disponível em `http://localhost:8090`

**Nota:** Com H2, os dados são perdidos ao reiniciar a aplicação. Para desenvolvimento e testes, isso é suficiente.

### Opção 1.1: Modo de Teste (Validação de CPF Desabilitada)

Se você quiser testar sem depender da API externa de validação de CPF:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

Neste modo, **qualquer CPF com formato válido** (11 dígitos) será aceito. Veja [CPFS_TESTE.md](CPFS_TESTE.md) para mais detalhes.

### Opção 2: Executar com PostgreSQL e RabbitMQ (Produção)

#### 2.1. Iniciar serviços com Docker Compose

```bash
docker-compose up -d
```

Isso irá iniciar:
- PostgreSQL na porta **5433** (para evitar conflito com PostgreSQL local)
- RabbitMQ na porta 5672 (Management UI na porta 15672)

**Nota:** Se você já tem PostgreSQL rodando na porta 5432, o Docker usará a porta 5433 automaticamente. Se precisar usar outra porta, consulte o arquivo [TROUBLESHOOTING.md](TROUBLESHOOTING.md).

#### 2.2. Executar a aplicação com perfil de produção

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Ou definir a variável de ambiente:

```bash
export SPRING_PROFILES_ACTIVE=prod
mvn spring-boot:run
```

#### 2.3. Configuração manual (se não usar Docker)

Edite o arquivo `src/main/resources/application-prod.yaml` ou defina as variáveis de ambiente:

```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/sessao_votacao
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres
export RABBITMQ_HOST=localhost
export RABBITMQ_PORT=5672
```

### Acessar H2 Console (apenas no perfil dev)

Quando rodando com H2, você pode acessar o console em:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:sessao_votacao`
- Username: `sa`
- Password: (vazio)

## Migrations

As migrations do Flyway são executadas automaticamente na inicialização da aplicação.

Arquivo: `src/main/resources/db/migration/V1__create_tables.sql`

## Testes

Execute os testes unitários:

```bash
mvn test
```

## Testando os Endpoints

Para exemplos práticos de comandos CURL para testar todos os endpoints, consulte o arquivo [CURL_EXAMPLES.md](CURL_EXAMPLES.md).

Exemplo rápido:

```bash
# Cadastrar pauta
curl -X POST http://localhost:8080/api/v1/pautas \
  -H "Content-Type: application/json" \
  -d '{"titulo": "Teste", "descricao": "Descrição"}'
```

## Funcionalidades Bônus Implementadas

### ✅ Bônus 1 - Integração com Sistema Externo
- Validação de CPF através da API externa `https://user-info.herokuapp.com/users/{cpf}`
- Verificação se o associado está apto para votar (`ABLE_TO_VOTE` / `UNABLE_TO_VOTE`)
- Implementado via Feign Client

### ✅ Bônus 2 - Mensageria e Filas
- Publicação automática do resultado da votação via RabbitMQ quando a sessão é encerrada
- Scheduler que verifica e encerra sessões automaticamente a cada 10 segundos
- Configuração de exchange e routing key customizáveis
- Endpoint administrativo para encerrar sessões manualmente (testes rápidos)
- Para mais detalhes, consulte [TESTE_MENSAGERIA_RAPIDO.md](TESTE_MENSAGERIA_RAPIDO.md)

### ✅ Bônus 3 - Performance
- Índices otimizados no banco de dados para consultas rápidas
- Constraints únicas para validação eficiente
- Arquitetura escalável (Hexagonal)
- Connection pooling nativo (HikariCP)
- Documentação de otimizações e testes de performance
- Para mais detalhes, consulte [BONUS_3_PERFORMANCE.md](BONUS_3_PERFORMANCE.md)

### ✅ Bônus 4 - Versionamento de API
- Estratégia: Versionamento por URL (`/api/v1/...`)
- Justificativa documentada
- Preparado para evolução (v2, v3, etc.)
- Compatibilidade com versões anteriores
- Para mais detalhes, consulte [BONUS_4_VERSIONAMENTO.md](BONUS_4_VERSIONAMENTO.md)

## Padrões de Projeto Utilizados

- **Repository Pattern**: Abstração da camada de persistência
- **Adapter Pattern**: Adaptadores para diferentes tecnologias (JPA, Feign, RabbitMQ)
- **Strategy Pattern**: Diferentes estratégias de validação e processamento
- **Factory Pattern**: Criação de entidades de domínio

## Princípios SOLID Aplicados

1. **Single Responsibility**: Cada classe tem uma única responsabilidade
2. **Open/Closed**: Extensível através de interfaces (ports), fechado para modificação
3. **Liskov Substitution**: Implementações podem ser substituídas sem quebrar o código
4. **Interface Segregation**: Interfaces específicas e coesas
5. **Dependency Inversion**: Dependências apontam para abstrações (interfaces)

## Logs

A aplicação utiliza SLF4J com Logback para logging. Os logs são configurados no `application.yaml`:

```yaml
logging:
  level:
    br.com.sicredi.votacao: INFO
```

## Tratamento de Erros

A aplicação possui um `GlobalExceptionHandler` que trata:

- `PautaNaoEncontradaException` → 404 Not Found
- `SessaoVotacaoNaoEncontradaException` → 404 Not Found
- `SessaoVotacaoEncerradaException` → 400 Bad Request
- `AssociadoJaVotouException` → 409 Conflict
- `AssociadoNaoAptoException` → 403 Forbidden
- Erros de validação → 400 Bad Request com detalhes

## Versionamento de API

A API utiliza **versionamento por URL**: `/api/v1/...`

Esta estratégia permite:
- Manter compatibilidade com versões anteriores
- Evolução independente de cada versão
- Clareza sobre qual versão está sendo utilizada
- Funcionar com qualquer cliente HTTP (sem headers customizados)

**Estratégia escolhida:** Versionamento por URL (Path Versioning)

**Justificativa:**
- Mais explícito e fácil de entender
- Funciona com qualquer cliente HTTP
- Cache-friendly (URLs diferentes = cache separado)
- RESTful e intuitivo

Para mais detalhes sobre a estratégia de versionamento, consulte [BONUS_4_VERSIONAMENTO.md](BONUS_4_VERSIONAMENTO.md).

## Documentação da API

### Swagger/OpenAPI

**Nota:** O Swagger UI está temporariamente desabilitado devido a incompatibilidade com Spring Boot 4.0.1. Veja [NOTA_SWAGGER.md](NOTA_SWAGGER.md) para mais detalhes.

### Documentação Disponível

A documentação completa da API está disponível em:

- **README.md** - Documentação geral e exemplos
- **CURL_EXAMPLES.md** - Exemplos práticos de comandos CURL
- **GUIA_TESTE_RAPIDO.md** - Guia rápido para testar a API

A documentação inclui:
- Descrição de todos os endpoints
- Exemplos de requisições e respostas
- Códigos de status HTTP
- Validações e regras de negócio
- Scripts de teste automatizados

## Observações

- A segurança da interface foi abstraída conforme especificado no requisito
- Todos os dados são persistidos no PostgreSQL
- A validação de associado é feita em tempo real via API externa
- O resultado da votação é publicado automaticamente via RabbitMQ quando a sessão encerra

## Padrão de Commits

Este projeto segue o padrão **Conventional Commits**. Para mais detalhes, consulte o arquivo [GUIA_COMMITS.md](GUIA_COMMITS.md).

**Exemplos:**
- `feat: implementar cadastro de pautas`
- `fix: corrigir erro de versionamento otimista no JPA`
- `docs: adicionar exemplos de CURL`
- `test: adicionar testes de integração para controllers`

## Autor

Desenvolvido seguindo as melhores práticas de desenvolvimento de software.
