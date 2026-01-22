# Bônus 4 - Versionamento de API

## Estratégia Implementada

✅ **Versionamento por URL** - `/api/v1/...`

## Estratégia Escolhida: Versionamento por URL

A API utiliza **versionamento por URL** (também conhecido como URI Versioning ou Path Versioning).

### Implementação Atual

Todos os endpoints seguem o padrão:
```
/api/v1/{recurso}
```

**Exemplos:**
- `POST /api/v1/pautas`
- `POST /api/v1/sessoes`
- `POST /api/v1/votos`
- `GET /api/v1/resultados/pautas/{pautaId}`

## Por que esta Estratégia?

### ✅ Vantagens

1. **Clareza e Transparência**
   - Fica explícito qual versão está sendo usada
   - Fácil de entender e documentar
   - Desenvolvedores sabem imediatamente a versão

2. **Compatibilidade**
   - Versões antigas continuam funcionando
   - Novas versões podem coexistir
   - Migração gradual possível

3. **Simplicidade**
   - Não requer headers customizados
   - Funciona com qualquer cliente HTTP
   - Fácil de testar e debugar

4. **Cache-Friendly**
   - URLs diferentes = cache separado
   - Evita problemas de cache entre versões

5. **RESTful**
   - Segue princípios REST
   - URLs representam recursos versionados

### ⚠️ Desvantagens (e como mitigar)

1. **URLs mais longas**
   - Mitigação: Versão é curta (`v1`, `v2`)

2. **Múltiplas URLs para o mesmo recurso**
   - Mitigação: Documentação clara e depreciação gradual

## Outras Estratégias Consideradas

### 1. Versionamento por Header (Rejeitado)

```
GET /api/pautas
Headers: API-Version: 1
```

**Por que não:**
- Menos explícito
- Requer configuração no cliente
- Mais difícil de debugar

### 2. Versionamento por Query Parameter (Rejeitado)

```
GET /api/pautas?version=1
```

**Por que não:**
- Menos RESTful
- Pode ser ignorado acidentalmente
- Menos claro

### 3. Versionamento por Content Negotiation (Rejeitado)

```
GET /api/pautas
Headers: Accept: application/vnd.api.v1+json
```

**Por que não:**
- Mais complexo
- Menos intuitivo
- Requer conhecimento técnico do cliente

## Estratégia de Evolução

### Versão Atual: v1

Todos os endpoints estão em `/api/v1/...`

### Quando Criar v2?

Criar nova versão quando houver:

1. **Breaking Changes:**
   - Remoção de campos obrigatórios
   - Mudança de tipos de dados
   - Mudança de comportamento significativa

2. **Mudanças Incompatíveis:**
   - Alteração de formato de resposta
   - Mudança de regras de negócio
   - Alteração de códigos HTTP

### Exemplo de Evolução

**v1 (Atual):**
```json
POST /api/v1/votos
{
  "sessaoVotacaoId": "uuid",
  "cpfAssociado": "12345678901",
  "tipoVoto": "SIM"
}
```

**v2 (Futuro - exemplo):**
```json
POST /api/v2/votos
{
  "sessaoId": "uuid",  // Nome mudou
  "associado": {
    "cpf": "12345678901",
    "nome": "João Silva"  // Novo campo
  },
  "voto": "SIM"  // Nome mudou
}
```

## Boas Práticas Implementadas

### 1. Consistência

Todos os endpoints seguem o mesmo padrão:
- `/api/v1/pautas`
- `/api/v1/sessoes`
- `/api/v1/votos`
- `/api/v1/resultados`
- `/api/v1/admin`

### 2. Documentação

A versão está clara na documentação:
- README.md menciona `/api/v1/...`
- Exemplos de CURL usam `/api/v1/...`
- Swagger (quando disponível) mostra a versão

### 3. Estrutura de Código

O código está organizado para facilitar versionamento:

```
src/main/java/.../infrastructure/web/controller/
├── PautaController.java          # v1
├── SessaoVotacaoController.java  # v1
├── VotoController.java           # v1
└── ResultadoController.java      # v1
```

**Para v2, seria:**
```
src/main/java/.../infrastructure/web/controller/
├── v1/
│   ├── PautaController.java
│   └── ...
└── v2/
    ├── PautaController.java
    └── ...
```

## Estratégia de Depreciação

Quando uma versão for descontinuada:

1. **Aviso de Depreciação:**
   ```
   GET /api/v1/pautas
   Headers: 
     Deprecation: true
     Sunset: 2025-12-31
   ```

2. **Período de Transição:**
   - Manter v1 funcionando por X meses
   - Documentar data de remoção
   - Oferecer migração guiada

3. **Remoção:**
   - Após período de transição
   - Comunicar com antecedência
   - Fornecer ferramentas de migração

## Exemplo de Implementação Futura (v2)

### Estrutura de Pacotes

```
controller/
├── v1/
│   ├── PautaV1Controller.java
│   └── ...
└── v2/
    ├── PautaV2Controller.java
    └── ...
```

### Configuração

```java
@RestController
@RequestMapping("/api/v2/pautas")
public class PautaV2Controller {
    // Nova implementação
}
```

## Comparação de Estratégias

| Estratégia | Clareza | Compatibilidade | Simplicidade | Cache |
|------------|---------|-----------------|--------------|-------|
| **URL (escolhida)** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| Header | ⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐ |
| Query Param | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐ |
| Content Negotiation | ⭐⭐ | ⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ |

## Recomendações

1. **Mantenha v1 funcionando** quando criar v2
2. **Documente mudanças** entre versões
3. **Forneça guia de migração** para desenvolvedores
4. **Monitore uso** de versões antigas
5. **Comunique depreciação** com antecedência

## Conclusão

A estratégia de **versionamento por URL** foi escolhida por ser:
- ✅ Clara e explícita
- ✅ Compatível com qualquer cliente
- ✅ Fácil de implementar e manter
- ✅ RESTful e cache-friendly
- ✅ Adequada para evolução gradual

A API está preparada para evoluir mantendo compatibilidade com versões anteriores.
