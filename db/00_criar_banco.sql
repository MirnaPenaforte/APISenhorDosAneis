-- Executar com psql em um banco administrativo (ex.: postgres), como um usuário
-- com CREATEDB. \gexec evita erro em uma segunda execução. Sem transação.
SELECT 'CREATE DATABASE lotr_curso'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'lotr_curso') \gexec
-- Os demais arquivos são executados com psql -d lotr_curso -v ON_ERROR_STOP=1 -f arquivo.sql.
