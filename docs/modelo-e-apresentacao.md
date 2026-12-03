# Modelo, decisões e apresentação — API O Senhor dos Anéis

## Contexto e escopo

Base: API Spring Boot de personagens já criada para uma apresentação. A disciplina solicita DDL/DML, índices, usuários/permissões, transações e reflexão. A versão anterior usava SQLite com uma tabela de personagens; esta entrega usa PostgreSQL e acrescenta `inventario` para demonstrar um relacionamento e uma operação crítica. Não foram recebidos o enunciado nem o modelo lógico da semana anterior; este modelo é uma proposta derivada do código existente e do exercício recebido, a validar com a professora/o professor.

## Modelo conceitual e lógico

```mermaid
erDiagram
    PERSONAGEM ||--o{ INVENTARIO : possui
    PERSONAGEM {
      bigint id PK
      varchar nome UK
      integer idade
      boolean vivo
      varchar melhor_feito
      varchar foto_url
    }
    INVENTARIO {
      bigint id_item PK
      bigint id_personagem FK
      varchar nome_item
      integer quantidade
    }
```

Um personagem pode possuir nenhum ou vários itens; cada linha de inventário pertence a um personagem. `id_personagem` aponta para `personagem.id`. `(id_personagem, nome_item)` é único: um mesmo item tem uma linha por dono e a quantidade dessa linha representa unidades disponíveis. `nome` de personagem é único neste modelo didático, não uma propriedade universal da obra. `ON DELETE RESTRICT` protege itens órfãos; exclusão de personagens que têm itens precisa de fluxo explícito. O PostgreSQL usa `bigint IDENTITY`, `varchar(255)`, `integer` e `boolean`. As colunas nullable da entidade JPA continuam nullable no SQL. O DDL é a autoridade do esquema, e `ddl-auto=validate` evita que a API faça mudanças automáticas.

## Regras e operação crítica

- `quantidade >= 0` e `idade >= 0` quando informada; `nome` e `vivo` obrigatórios.
- Transferir exige quantidade positiva, dois personagens diferentes, origem existente e saldo suficiente.
- A API executa débito e crédito na mesma transação Spring; erro no crédito desfaz o débito. Bloqueios nos personagens em ordem estável coordenam transferências entre as mesmas pessoas, evitando perda de atualização e reduzindo risco de deadlock por ordem inversa.
- O script SQL demonstra separadamente baixa de estoque com `BEGIN`/`COMMIT`, seguida de tentativa acima do saldo e `ROLLBACK` verificado. A demonstração SQL não é a mesma chamada HTTP de transferência.
- Sem autenticação HTTP: as roles do banco restringem o acesso ao SGBD; não substituem identidade/autorização de clientes da API.

## Índices e segurança

`UNIQUE(nome)` já cria índice; mais dois explícitos: `idx_personagem_vivo` (filtro `vivo`) e `idx_inventario_personagem_quantidade` (busca por dono e quantidade ordenada). Em cinco registros, o otimizador pode preferir varredura sequencial; `enable_seqscan=off` no script `03` é só demonstração temporária de elegibilidade. A role admin tem SELECT/INSERT/UPDATE/DELETE; analista só SELECT; aplicação pode CRUD de personagem e leitura/inserção/atualização de inventário sem DELETE. O teste de permissão captura SQLSTATE 42501. As contas são criadas sem senha versionada; provisionamento externo é indispensável para uso real.

## Evidências e limitações

Executamos os scripts `00` a `05` com `psql -v ON_ERROR_STOP=1` no PostgreSQL 16 descartável: 5 personagens e 5 itens; índice composto utilizado no EXPLAIN demonstrativo; DELETE do analista negado; baixa 10 → 8 confirmada; tentativa de 999 não alterou saldo após ROLLBACK. `./mvnw test` com esquema PostgreSQL real passou com oito testes e zero falhas. Os testes de transferência cobrem sucesso, saldo insuficiente, item preexistente no destino e rollback se o crédito falhar. Não foi feita migração dos registros SQLite originais, nem teste de produção, segurança HTTP ou avaliação quantitativa de desempenho.

## Pitch individual (aprox. 3 minutos, adaptar à própria fala)

1. **Problema e base:** “Parti da API Spring Boot de personagens que já havia desenvolvido. Ela tinha CRUD e SQLite; nesta atividade de banco de dados, separei uma versão PostgreSQL para demonstrar integridade, governança e transações.”
2. **Modelo e DDL/DML:** “A tabela personagem guarda os dados da API. A tabela inventario se relaciona com ela por chave estrangeira; há regras de quantidade não negativa e unicidade por personagem e item. Os scripts inserem cinco registros em cada tabela.”
3. **Otimização e segurança:** “Criei índices para filtros de personagens vivos e itens de um personagem. Com poucos dados, o plano pode escolher varredura sequencial, então o EXPLAIN demonstrativo força a comparação sem deixar essa configuração ligada. Admin escreve e exclui; analista só lê. O script prova que DELETE pelo analista é negado.”
4. **Transação e fechamento:** “Uma transferência de item debita a origem e credita o destino na mesma transação; se faltar estoque ou o crédito falhar, o estado não fica parcialmente alterado. O SQL também demonstra COMMIT e ROLLBACK. Índices em excesso custam escrita e espaço; permissões mínimas limitam danos.”

### Possíveis perguntas (2 minutos)

- **Por que inventário?** A API original tinha só personagem; uma segunda tabela permite demonstrar FK e transação de estoque com contexto coerente, sem fingir que já existia.
- **Índice foi usado?** No EXPLAIN demonstrativo com `seqscan` temporariamente desativado, sim. Em cinco linhas isso não prova ganho real; seria necessário medir uma carga representativa.
- **Se crédito falhar?** A anotação `@Transactional` reverte o débito da mesma transação; há teste automatizado que força falha de escrita no destino.
- **Analista consegue DELETE pela API?** A API não autentica usuários HTTP. A restrição demonstrada é do usuário do PostgreSQL, não do solicitante HTTP; autenticação/autorização seriam necessárias em uma implantação real.
- **Por que não usar postgres na API?** A conta `lotr_app` possui somente os privilégios necessários. O superusuário foi usado apenas no ambiente descartável de preparação/verificação.

## Referências internas

- `db/00_criar_banco.sql` a `db/05_transacoes.sql` e `db/README.md`.
- `src/main/java/com/academic/LOTR/` e `src/test/java/com/academic/LOTR/`.
- `README.md` e `API.md` desta entrega; enunciado recebido pela estudante em anexo na conversa.
