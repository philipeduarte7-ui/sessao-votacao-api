# Documento de Requisitos - API de Sessão de Votação

## Objetivo

Desenvolver uma solução back-end para gerenciar sessões de votação em assembleias cooperativas, onde cada associado possui um voto e as decisões são tomadas através de votações.

---

## Funcionalidades Principais

### 1. Cadastrar uma nova pauta
- O sistema deve permitir a criação de novos tópicos/propostas para serem votados
- **Endpoint:** REST API para criação de pautas
- **Persistência:** As pautas devem ser persistidas (não podem ser perdidas ao reiniciar a aplicação)

### 2. Abrir uma sessão de votação para uma pauta
- Uma sessão de votação deve ser aberta para uma pauta específica
- **Duração da sessão:**
  - Pode ser especificada no momento da abertura
  - Se não for especificada, o padrão é **1 minuto**
- **Endpoint:** REST API para abrir sessão

### 3. Receber votos dos associados
- **Tipos de voto:** Apenas "Sim" (Yes) ou "Não" (No)
- **Identificação:** Cada associado é identificado por um ID único
- **Regra de negócio:** Um associado pode votar apenas **uma vez por pauta**
- **Endpoint:** REST API para receber votos
- **Persistência:** Os votos devem ser persistidos

### 4. Contabilizar votos e fornecer resultado
- O sistema deve ser capaz de contabilizar os votos de uma pauta
- Deve apresentar o resultado final da votação
- **Endpoint:** REST API para consultar resultado

---

## Diretrizes Técnicas Gerais

### Segurança
- Para fins deste exercício, a segurança da interface pode ser abstraída
- Qualquer chamada às interfaces pode ser considerada autorizada

### Stack Tecnológica
- Livre escolha de linguagem, frameworks e bibliotecas
- Desde que não infrinjam direitos de uso

### Persistência
- **CRÍTICO:** Pautas e votos devem ser persistidos
- Nenhum dado pode ser perdido ao reiniciar a aplicação

---

## Tarefas Bônus

### Bônus 1 - Integração com sistema externo

**Objetivo:** Validar se um associado está apto a votar através de integração externa.

- **Endpoint externo:** `GET https://user-info.herokuapp.com/users/{cpf}`
- **Identificação:** Associado identificado por CPF (Cadastro de Pessoa Física)
- **Comportamento:**
  - **CPF inválido:** API externa retorna HTTP 404 (Not Found)
  - **CPF válido:** API externa retorna status de habilitação:
    - `"status": "ABLE_TO_VOTE"` - Associado pode votar
    - `"status": "UNABLE_TO_VOTE"` - Associado não pode votar
- **Exemplos de resposta:**
  ```json
  // GET /users/19839091069
  // 200 OK
  {
    "status": "ABLE_TO_VOTE"
  }
  
  // GET /users/62289608068
  // 200 OK
  {
    "status": "UNABLE_TO_VOTE"
  }
  ```

### Bônus 2 - Mensageria e filas

**Objetivo:** Comunicar o resultado da votação ao restante da plataforma.

- Quando a sessão de votação for encerrada, uma mensagem com o resultado deve ser publicada
- **Sugestão:** Utilizar mensageria (RabbitMQ já está nas dependências do projeto)

### Bônus 3 - Performance

**Objetivo:** Garantir que a aplicação suporte cenários com centenas de milhares de votos.

- A aplicação deve ser projetada para lidar eficientemente com alta carga
- **Sugestão:** Realizar testes de performance para validar o comportamento

### Bônus 4 - Versionamento de API

**Questão:** Como você versionaria a API da sua aplicação? Qual estratégia utilizaria?

---

## Critérios de Avaliação

Os seguintes aspectos serão analisados na solução desenvolvida:

1. **Simplicidade no design da solução**
   - Evitar over-engineering

2. **Organização do código**

3. **Arquitetura do projeto**

4. **Boas práticas de programação**
   - Manutenibilidade
   - Legibilidade
   - Etc.

5. **Potenciais bugs**

6. **Tratamento de erros e exceções**

7. **Breve explicação das escolhas de design**
   - Justificativa das decisões tomadas

8. **Uso de testes automatizados e ferramentas de qualidade**

9. **Limpeza do código**

10. **Documentação do código e da API**

11. **Logs da aplicação**

12. **Mensagens de commit e organização**

---

## Observações Importantes

1. **Não iniciar o teste sem esclarecer todas as dúvidas**

2. **Execução para testes:**
   - A aplicação será executada para testes
   - Garantir que dependências externas sejam tratadas
   - Fornecer instruções claras de execução, se houver alguma especial

3. **Testes:**
   - Testar a solução minuciosamente para evitar bugs

---

## Resumo das Entregas Esperadas

### Obrigatórias:
- ✅ API REST para cadastrar pautas
- ✅ API REST para abrir sessão de votação (com duração configurável, padrão 1 minuto)
- ✅ API REST para receber votos (Sim/Não, validação de voto único por associado/pauta)
- ✅ API REST para consultar resultado da votação
- ✅ Persistência de dados (pautas e votos)
- ✅ Aplicação executável e testável

### Bônus (opcionais, mas valorizados):
- ⭐ Integração com API externa para validação de CPF e habilitação para votar
- ⭐ Publicação de resultado via mensageria quando sessão encerrar
- ⭐ Otimização para alta performance (centenas de milhares de votos)
- ⭐ Estratégia de versionamento de API

---

## Observações para Desenvolvimento

### Stack Identificada no Projeto:
- **Java 17**
- **Spring Boot 4.0.1**
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway** (migrações de banco)
- **RabbitMQ** (mensageria)
- **OpenFeign** (cliente HTTP para integração externa)
- **Validation** (validações)
- **Lombok**

### Arquitetura a Ser Implementada:
- **Arquitetura Hexagonal** (Ports & Adapters)
- **Princípios SOLID**
- **Clean Code e Clean Architecture**
- **Padrões de projeto** quando aplicável
- **Testes unitários efetivos**
