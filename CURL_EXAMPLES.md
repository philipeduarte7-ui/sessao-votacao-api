# Exemplos de CURL para Testar os Endpoints

Este documento contém exemplos práticos de comandos CURL para testar todos os endpoints da API.

**Base URL:** `http://localhost:8080`

---

## 1. Cadastrar Pauta

**Endpoint:** `POST /api/v1/pautas`

```bash
curl -X POST http://localhost:8080/api/v1/pautas \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Aprovação de novo estatuto",
    "descricao": "Votação para aprovar o novo estatuto da cooperativa"
  }'
```

**Resposta esperada:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Exemplo com resposta formatada:**
```bash
curl -X POST http://localhost:8080/api/v1/pautas \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Aprovação de novo estatuto",
    "descricao": "Votação para aprovar o novo estatuto da cooperativa"
  }' | jq
```

---

## 2. Abrir Sessão de Votação

**Endpoint:** `POST /api/v1/sessoes`

**Importante:** Use o `id` retornado ao cadastrar a pauta no campo `pautaId`.

### 2.1. Abrir sessão com duração padrão (1 minuto)

```bash
curl -X POST http://localhost:8080/api/v1/sessoes \
  -H "Content-Type: application/json" \
  -d '{
    "pautaId": "550e8400-e29b-41d4-a716-446655440000"
  }'
```

### 2.2. Abrir sessão com duração customizada (5 minutos)

```bash
curl -X POST http://localhost:8080/api/v1/sessoes \
  -H "Content-Type: application/json" \
  -d '{
    "pautaId": "550e8400-e29b-41d4-a716-446655440000",
    "duracaoMinutos": 5
  }'
```

**Resposta esperada:**
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001"
}
```

---

## 3. Registrar Voto

**Endpoint:** `POST /api/v1/votos`

**Importante:** 
- Use o `id` da sessão retornado ao abrir a sessão
- O CPF deve ser válido para passar na validação externa (ex: 19839091069, 62289608068)
- Tipos de voto: `SIM` ou `NAO`

### 3.1. Votar SIM

```bash
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d '{
    "sessaoVotacaoId": "660e8400-e29b-41d4-a716-446655440001",
    "cpfAssociado": "19839091069",
    "tipoVoto": "SIM"
  }'
```

### 3.2. Votar NÃO

```bash
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d '{
    "sessaoVotacaoId": "660e8400-e29b-41d4-a716-446655440001",
    "cpfAssociado": "62289608068",
    "tipoVoto": "NAO"
  }'
```

**Resposta esperada:** `201 Created` (sem corpo)

---

## 4. Consultar Resultado da Votação

**Endpoint:** `GET /api/v1/resultados/pautas/{pautaId}`

**Importante:** Use o `id` da pauta (não da sessão).

```bash
curl -X GET http://localhost:8080/api/v1/resultados/pautas/550e8400-e29b-41d4-a716-446655440000
```

**Resposta esperada:**
```json
{
  "pautaId": "550e8400-e29b-41d4-a716-446655440000",
  "sessaoVotacaoId": "660e8400-e29b-41d4-a716-446655440001",
  "totalVotos": 2,
  "votosSim": 1,
  "votosNao": 1,
  "resultado": "EMPATE"
}
```

**Exemplo com resposta formatada:**
```bash
curl -X GET http://localhost:8080/api/v1/resultados/pautas/550e8400-e29b-41d4-a716-446655440000 | jq
```

---

## Fluxo Completo de Teste

Aqui está um exemplo completo de teste do início ao fim:

### Passo 1: Cadastrar uma pauta
```bash
PAUTA_ID=$(curl -s -X POST http://localhost:8080/api/v1/pautas \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Aprovação de novo estatuto",
    "descricao": "Votação para aprovar o novo estatuto da cooperativa"
  }' | jq -r '.id')

echo "Pauta criada com ID: $PAUTA_ID"
```

### Passo 2: Abrir sessão de votação (5 minutos)
```bash
SESSAO_ID=$(curl -s -X POST http://localhost:8080/api/v1/sessoes \
  -H "Content-Type: application/json" \
  -d "{
    \"pautaId\": \"$PAUTA_ID\",
    \"duracaoMinutos\": 5
  }" | jq -r '.id')

echo "Sessão aberta com ID: $SESSAO_ID"
```

### Passo 3: Registrar votos
```bash
# Voto SIM
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d "{
    \"sessaoVotacaoId\": \"$SESSAO_ID\",
    \"cpfAssociado\": \"19839091069\",
    \"tipoVoto\": \"SIM\"
  }"

# Voto NÃO
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d "{
    \"sessaoVotacaoId\": \"$SESSAO_ID\",
    \"cpfAssociado\": \"62289608068\",
    \"tipoVoto\": \"NAO\"
  }"

# Mais um voto SIM
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d "{
    \"sessaoVotacaoId\": \"$SESSAO_ID\",
    \"cpfAssociado\": \"12345678901\",
    \"tipoVoto\": \"SIM\"
  }"
```

### Passo 4: Consultar resultado
```bash
curl -X GET http://localhost:8080/api/v1/resultados/pautas/$PAUTA_ID | jq
```

---

## Testes de Validação e Erros

### Teste 1: Tentar votar duas vezes com o mesmo CPF
```bash
# Primeiro voto
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d '{
    "sessaoVotacaoId": "660e8400-e29b-41d4-a716-446655440001",
    "cpfAssociado": "19839091069",
    "tipoVoto": "SIM"
  }'

# Tentar votar novamente (deve retornar erro 409)
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d '{
    "sessaoVotacaoId": "660e8400-e29b-41d4-a716-446655440001",
    "cpfAssociado": "19839091069",
    "tipoVoto": "NAO"
  }'
```

**Resposta esperada:**
```json
{
  "timestamp": "2026-01-21T21:59:37.519",
  "status": 409,
  "error": "Conflict",
  "message": "Associado já votou nesta sessão: 19839091069"
}
```

### Teste 2: Tentar votar em sessão encerrada
```bash
# Aguardar a sessão encerrar (se foi criada com 1 minuto) e tentar votar
curl -X POST http://localhost:8080/api/v1/votos \
  -H "Content-Type: application/json" \
  -d '{
    "sessaoVotacaoId": "660e8400-e29b-41d4-a716-446655440001",
    "cpfAssociado": "19839091069",
    "tipoVoto": "SIM"
  }'
```

**Resposta esperada:**
```json
{
  "timestamp": "2026-01-21T21:59:37.519",
  "status": 400,
  "error": "Bad Request",
  "message": "Sessão de votação está encerrada: 660e8400-e29b-41d4-a716-446655440001"
}
```

### Teste 3: Tentar cadastrar pauta sem título
```bash
curl -X POST http://localhost:8080/api/v1/pautas \
  -H "Content-Type: application/json" \
  -d '{
    "descricao": "Pauta sem título"
  }'
```

**Resposta esperada:**
```json
{
  "timestamp": "2026-01-21T21:59:37.519",
  "status": 400,
  "error": "Bad Request",
  "message": "Dados inválidos",
  "errors": {
    "titulo": "Título é obrigatório"
  }
}
```

### Teste 4: Consultar resultado de pauta sem sessão
```bash
curl -X GET http://localhost:8080/api/v1/resultados/pautas/00000000-0000-0000-0000-000000000000
```

**Resposta esperada:**
```json
{
  "timestamp": "2026-01-21T21:59:37.519",
  "status": 404,
  "error": "Not Found",
  "message": "Sessão de votação não encontrada para pauta: 00000000-0000-0000-0000-000000000000"
}
```

---

## CPFs Válidos para Teste

A API externa de validação aceita alguns CPFs específicos. Use estes para testes:

- **19839091069** - Retorna `ABLE_TO_VOTE` (pode votar)
- **62289608068** - Retorna `UNABLE_TO_VOTE` (não pode votar)
- Qualquer outro CPF - Retorna `404 Not Found` (CPF inválido)

---

## Dicas

1. **Salvar IDs em variáveis:** Use variáveis de ambiente para facilitar os testes:
   ```bash
   export PAUTA_ID="550e8400-e29b-41d4-a716-446655440000"
   export SESSAO_ID="660e8400-e29b-41d4-a716-446655440001"
   ```

2. **Usar jq para formatar JSON:** Instale `jq` para ver respostas formatadas:
   ```bash
   # Linux/Mac
   sudo apt-get install jq  # ou brew install jq
   
   # Windows (via Chocolatey)
   choco install jq
   ```

3. **Verificar status HTTP:** Use `-v` ou `-i` para ver headers:
   ```bash
   curl -i -X POST http://localhost:8080/api/v1/pautas ...
   ```

4. **Testar com diferentes cenários:**
   - Sessão com muitos votos
   - Sessão com empate
   - Sessão apenas com votos SIM
   - Sessão apenas com votos NÃO

---

## Exemplo de Script Completo (Bash)

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "=== 1. Cadastrando Pauta ==="
PAUTA_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/pautas \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Teste de Votação",
    "descricao": "Pauta para teste da API"
  }')

PAUTA_ID=$(echo $PAUTA_RESPONSE | jq -r '.id')
echo "Pauta ID: $PAUTA_ID"

echo -e "\n=== 2. Abrindo Sessão de Votação ==="
SESSAO_RESPONSE=$(curl -s -X POST $BASE_URL/api/v1/sessoes \
  -H "Content-Type: application/json" \
  -d "{
    \"pautaId\": \"$PAUTA_ID\",
    \"duracaoMinutos\": 5
  }")

SESSAO_ID=$(echo $SESSAO_RESPONSE | jq -r '.id')
echo "Sessão ID: $SESSAO_ID"

echo -e "\n=== 3. Registrando Votos ==="
for i in {1..3}; do
  curl -s -X POST $BASE_URL/api/v1/votos \
    -H "Content-Type: application/json" \
    -d "{
      \"sessaoVotacaoId\": \"$SESSAO_ID\",
      \"cpfAssociado\": \"19839091069\",
      \"tipoVoto\": \"SIM\"
    }" && echo " - Voto $i registrado"
done

echo -e "\n=== 4. Consultando Resultado ==="
curl -s -X GET $BASE_URL/api/v1/resultados/pautas/$PAUTA_ID | jq

echo -e "\n=== Teste Concluído ==="
```

Salve como `test-api.sh`, dê permissão de execução (`chmod +x test-api.sh`) e execute: `./test-api.sh`
