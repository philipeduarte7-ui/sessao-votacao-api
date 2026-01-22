# Bônus 3 - Performance

## Status da Implementação

✅ **Otimizações Implementadas** | ⚠️ **Testes de Performance** (documentação e guia)

## Otimizações Implementadas

### 1. Índices no Banco de Dados

Foram criados índices nas tabelas para melhorar performance em consultas:

```sql
CREATE INDEX IF NOT EXISTS idx_sessao_pauta ON sessao_votacao(pauta_id);
CREATE INDEX IF NOT EXISTS idx_voto_sessao ON voto(sessao_votacao_id);
CREATE INDEX IF NOT EXISTS idx_voto_cpf ON voto(cpf_associado);
```

**Benefícios:**
- Consultas por `pauta_id` são mais rápidas
- Busca de votos por sessão é otimizada
- Validação de CPF duplicado é mais eficiente

### 2. Constraint Única para Evitar Duplicatas

```sql
CONSTRAINT uk_voto_sessao_cpf UNIQUE (sessao_votacao_id, cpf_associado)
```

**Benefício:** Validação de voto duplicado é feita no banco, mais rápido que verificação em código.

### 3. Arquitetura Otimizada

- **Arquitetura Hexagonal:** Separação clara permite otimizações pontuais
- **Transações otimizadas:** Uso de `@Transactional` apenas onde necessário
- **Queries eficientes:** Uso de JPA com queries otimizadas

### 4. Connection Pooling

Spring Boot usa HikariCP por padrão, que é otimizado para alta concorrência.

## Otimizações Adicionais Recomendadas

### 1. Batch Insert para Votos

Para cenários com centenas de milhares de votos, considere implementar batch insert:

```yaml
spring:
  jpa:
    properties:
      hibernate:
        jdbc:
          batch_size: 50
        order_inserts: true
        order_updates: true
```

### 2. Cache de Validação de CPF

Implementar cache para evitar chamadas repetidas à API externa:

```java
@Cacheable(value = "cpf-validation", key = "#cpf")
public boolean associadoPodeVotar(String cpf) {
    // ...
}
```

### 3. Leitura Otimizada de Resultados

Para contabilização de votos, usar agregação no banco:

```sql
SELECT 
    COUNT(*) as total,
    COUNT(CASE WHEN tipo_voto = 'SIM' THEN 1 END) as votos_sim,
    COUNT(CASE WHEN tipo_voto = 'NAO' THEN 1 END) as votos_nao
FROM voto
WHERE sessao_votacao_id = ?
```

### 4. Connection Pool Configurado

Adicionar configuração de pool no `application-prod.yaml`:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

## Testes de Performance

### Ferramentas Recomendadas

#### 1. Apache JMeter

**Configuração básica:**
- Threads: 1000 (usuários simultâneos)
- Ramp-up: 60 segundos
- Loop: 10 (10 requisições por usuário)
- Endpoint: `POST /api/v1/votos`

**Cenário de teste:**
- 100.000 votos simultâneos
- Múltiplas sessões de votação
- Medir: tempo de resposta, throughput, erros

#### 2. Gatling (Recomendado para Scala/Java)

**Exemplo de script Gatling:**

```scala
class VotacaoSimulation extends Simulation {
  val httpProtocol = http.baseUrl("http://localhost:8090")
  
  val votacaoScenario = scenario("Registrar Votos")
    .exec(http("votar")
      .post("/api/v1/votos")
      .body(StringBody("""{"sessaoVotacaoId":"...","cpfAssociado":"12345678901","tipoVoto":"SIM"}"""))
      .check(status.is(201)))
  
  setUp(
    votacaoScenario.inject(
      rampUsers(10000) during (60 seconds)
    )
  ).protocols(httpProtocol)
}
```

#### 3. K6 (JavaScript)

```javascript
import http from 'k6/http';
import { check } from 'k6';

export const options = {
  stages: [
    { duration: '30s', target: 100 },
    { duration: '1m', target: 1000 },
    { duration: '30s', target: 0 },
  ],
};

export default function () {
  const payload = JSON.stringify({
    sessaoVotacaoId: 'uuid',
    cpfAssociado: '12345678901',
    tipoVoto: 'SIM'
  });
  
  const res = http.post('http://localhost:8090/api/v1/votos', payload, {
    headers: { 'Content-Type': 'application/json' },
  });
  
  check(res, { 'status was 201': (r) => r.status == 201 });
}
```

### Métricas a Observar

1. **Throughput:** Requisições por segundo
2. **Latência:** Tempo de resposta (p50, p95, p99)
3. **Taxa de erro:** Percentual de requisições com erro
4. **Uso de recursos:** CPU, memória, conexões de banco

### Cenários de Teste

#### Cenário 1: Carga Normal
- 1.000 usuários simultâneos
- 10.000 votos totais
- Duração: 5 minutos

#### Cenário 2: Carga Alta
- 10.000 usuários simultâneos
- 100.000 votos totais
- Duração: 10 minutos

#### Cenário 3: Pico de Carga
- 50.000 usuários simultâneos
- 500.000 votos totais
- Duração: 15 minutos

## Monitoramento em Produção

### 1. Spring Boot Actuator

Adicionar dependência:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Configurar:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

### 2. Métricas Importantes

- `http.server.requests` - Requisições HTTP
- `jdbc.connections.active` - Conexões ativas
- `jvm.memory.used` - Uso de memória
- `process.cpu.usage` - Uso de CPU

## Recomendações para Alta Performance

### 1. Banco de Dados

- **Particionamento:** Particionar tabela `voto` por data ou sessão
- **Read Replicas:** Para consultas de resultado
- **Connection Pool:** Ajustar tamanho conforme carga

### 2. Aplicação

- **Async Processing:** Processar validação de CPF de forma assíncrona
- **Cache:** Cache de resultados de votação
- **Batch Processing:** Processar votos em lote

### 3. Infraestrutura

- **Load Balancer:** Distribuir carga entre instâncias
- **Horizontal Scaling:** Múltiplas instâncias da aplicação
- **CDN:** Para conteúdo estático (se houver)

## Script de Teste de Performance Simples

Crie um script para testar performance básica:

```bash
#!/bin/bash

# Teste de carga simples com Apache Bench
ab -n 10000 -c 100 -p voto.json -T application/json \
  http://localhost:8090/api/v1/votos
```

## Conclusão

A aplicação foi projetada com otimizações básicas para suportar alta carga:
- ✅ Índices no banco de dados
- ✅ Constraints para validação eficiente
- ✅ Arquitetura escalável
- ✅ Connection pooling nativo

Para cenários com centenas de milhares de votos, recomenda-se:
- Implementar testes de performance
- Ajustar configurações de pool
- Considerar cache e processamento assíncrono
- Monitorar métricas em produção
