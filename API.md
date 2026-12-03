# API de personagens — O Senhor dos Anéis

API REST local para consultar e manter personagens e transferir itens do inventário. Esta documentação descreve o comportamento implementado no projeto Spring Boot; não há autenticação HTTP configurada no protótipo. As permissões do PostgreSQL são uma camada distinta.

## Acesso

- URL base local: `http://localhost:8080`
- Recurso: `/api/personagem`
- Formato: JSON (`Content-Type: application/json` nos corpos das requisições)
- Banco configurado: PostgreSQL `lotr_curso` (`DB_URL`, `DB_USER`, `DB_PASSWORD`); execute antes os scripts em `db/` e provisione a conta `lotr_app` sem colocar senha no Git. `ddl-auto=validate` confere o esquema, não cria tabelas. O SQLite da versão anterior não é migrado automaticamente.

## Modelo de dados

| Campo | Tipo JSON | Descrição |
|---|---|---|
| `id` | inteiro | Identificador gerado pelo servidor; aparece nas respostas. Não é enviado na criação/atualização. |
| `nome` | string ou `null` | Nome do personagem. |
| `idade` | inteiro ou `null` | Idade informada para o personagem; pode ser desconhecida. |
| `vivo` | booleano | Estado vivo/morto. |
| `melhorFeito` | string ou `null` | Descrição de um feito marcante. |
| `fotoUrl` | string ou `null` | URL da imagem exibida pelo frontend. |

Os DTOs não declaram validações de campos obrigatórios ou de formato. Portanto, não presuma validação de URL, limites de idade ou rejeição de valores ausentes.

## Endpoints

| Método | Rota | Sucesso | Descrição |
|---|---|---|---|
| `GET` | `/api/personagem` | `200 OK` | Lista todos os personagens. |
| `GET` | `/api/personagem/{id}` | `200 OK` | Busca um personagem pelo ID. |
| `POST` | `/api/personagem` | `201 Created` | Cria um personagem e retorna o registro com ID. |
| `PUT` | `/api/personagem/{id}` | `200 OK` | Substitui os campos do registro pelos valores recebidos e retorna o registro atualizado. |
| `PATCH` | `/api/personagem/{id}` | `200 OK` | Atualiza somente os campos recebidos e retorna o registro atualizado. |
| `DELETE` | `/api/personagem/{id}` | `204 No Content` | Exclui o registro; não retorna corpo. |

Uma busca, atualização ou exclusão de ID inexistente resulta em `404 Not Found` (`Personagem não encontrado`). Se o personagem possuir itens no inventário, o banco impede a exclusão por FK `ON DELETE RESTRICT`; o CRUD herdado não traduz especificamente essa violação em resposta amigável.

## Exemplos

### Listar

```bash
curl -i http://localhost:8080/api/personagem
```

Resposta: array JSON, inclusive `[]` quando não há registros.

### Consultar por ID

```bash
curl -i http://localhost:8080/api/personagem/1
```

### Criar

```bash
curl -i -X POST http://localhost:8080/api/personagem \
  -H 'Content-Type: application/json' \
  -d '{
    "nome": "Aragorn",
    "idade": 87,
    "vivo": true,
    "melhorFeito": "Liderou os Povos Livres na Guerra do Anel.",
    "fotoUrl": "https://exemplo.com/aragorn.jpg"
  }'
```

A resposta `201 Created` inclui `id` e os campos do personagem.

### Substituir todos os campos com PUT

```bash
curl -i -X PUT http://localhost:8080/api/personagem/1 \
  -H 'Content-Type: application/json' \
  -d '{
    "nome": "Aragorn",
    "idade": 88,
    "vivo": true,
    "melhorFeito": "Foi coroado Rei de Gondor.",
    "fotoUrl": "https://exemplo.com/aragorn.jpg"
  }'
```

`PUT` atribui os valores do corpo aos campos. Envie o conjunto completo de valores que deseja manter; campos omitidos não são preservados automaticamente (e `vivo`, por ser booleano primitivo no DTO, assume `false` quando não informado).

### Atualizar parcialmente com PATCH

```bash
curl -i -X PATCH http://localhost:8080/api/personagem/1 \
  -H 'Content-Type: application/json' \
  -d '{"vivo": false, "melhorFeito": "Defendeu Merry e Pippin."}'
```

No `PATCH`, campos omitidos ou enviados como `null` permanecem inalterados. Para `vivo`, envie `true` ou `false` explicitamente. Como `null` é interpretado como “não alterar”, não é possível limpar um campo para `null` com este endpoint.

### Excluir

```bash
curl -i -X DELETE http://localhost:8080/api/personagem/1
```

Resposta de sucesso: `204 No Content`, sem corpo.

## Observações

- Não há autenticação ou autorização configurada. Executar localmente não garante, por si só, restrição de acesso à rede; não exponha a aplicação a redes não confiáveis.
- O formato do corpo de erro para JSON inválido ou outras falhas não está definido nesta documentação como contrato da API.
- A API e o frontend precisam estar acessíveis no mesmo host/porta ou ter configuração de origem cruzada apropriada. A configuração observada serve o frontend como recurso estático da aplicação.
- A disponibilidade das imagens depende dos endereços externos informados em `fotoUrl` e da conexão do navegador.
- A listagem e consulta individual retornam a entidade; criação e atualizações retornam o DTO de resposta, que inclui `id`.
- O nome do personagem deve ser único e não nulo no banco; o inventário contém `nome_item`, `quantidade` e referência ao personagem. A API ainda não possui CRUD geral de inventário nem tela dedicada.

## Transferência de inventário

```http
POST /api/inventario/{id_item}/transferencias
Content-Type: application/json

{"destinoId":2,"quantidade":3}
```

Resposta `200 OK`: `{"quantidadeOrigem":2,"quantidadeDestino":3}` para uma origem que possuía cinco unidades. Quantidade não positiva retorna `400 Bad Request`; item ou personagem de destino ausente, `404 Not Found`; saldo insuficiente, `409 Conflict`. Origem e destino iguais retornam `400 Bad Request`. A operação bloqueia os personagens e usa uma transação PostgreSQL: se o crédito falhar, o débito é revertido. Os IDs dependem dos dados carregados; o exemplo não presume um banco no estado inicial após testes.

## Verificação

Na versão SQLite original, em 03/11/2026, `GET http://localhost:8080/api/personagem` retornou dez registros naquele banco. **Esse resultado não descreve o PostgreSQL desta entrega.** Nesta cópia, os scripts de demonstração inserem cinco personagens e cinco itens; os testes automatizados passaram em banco PostgreSQL descartável, mas não foi realizada uma medição HTTP de servidor publicado.
