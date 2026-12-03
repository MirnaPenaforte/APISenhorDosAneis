# Scripts PostgreSQL (banco `lotr_curso`)

Executar em ordem, em uma instalação PostgreSQL isolada. Os scripts 01–05 não são migrações reexecutáveis: use um banco novo. Não executar sobre um banco com dados reais. É necessário um operador com `CREATEDB` para o passo 00 e com `CREATEROLE` e propriedade das tabelas para o passo 04. Exemplo com `psql` (autenticação configurada fora do repositório):

```sh
psql -X -v ON_ERROR_STOP=1 -d postgres -f db/00_criar_banco.sql
for f in db/0[1-5]_*.sql; do
  psql -X -v ON_ERROR_STOP=1 -d lotr_curso -f "$f"
done
```

As contas `lotr_admin`, `lotr_analista` e `lotr_app` são criadas com `LOGIN`, sem senha no código: configurar autenticação/segredos por fora antes de conexões de aplicação. O teste de exclusão assume `SET ROLE lotr_analista`, captura especificamente o erro PostgreSQL `42501` e verifica que nenhum dado foi removido. `lotr_app` pode fazer CRUD de personagem (como a API atual) e ler/inserir/atualizar inventário, mas não excluir seus itens. O FK `ON DELETE RESTRICT` impede remover um personagem enquanto possuir itens; a aplicação precisaria tratar isso explicitamente. A API desta entrega usa PostgreSQL com `DB_URL`, `DB_USER` e `DB_PASSWORD`; os scripts não migram o arquivo SQLite antigo. A aplicação usa `ddl-auto=validate` e depende de execução prévia do DDL. O teste de integração cria esquema próprio em banco descartável, nunca sobre dados reais.

O conjunto pequeno de teste costuma produzir varredura sequencial; o script 03 desativa `seqscan` apenas durante os `EXPLAIN` demonstrativos e restaura a configuração depois. O índice `UNIQUE(nome)` também é um índice B-tree. Índices demais consomem espaço e atrasam inserções/atualizações/exclusões porque cada escrita também atualiza índices. Menor privilégio limita o impacto de bugs ou credenciais comprometidas: analistas só leem e a aplicação não pode excluir itens de inventário.
