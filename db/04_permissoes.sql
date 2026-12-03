-- Executar como dono das tabelas, com CREATEROLE, no banco lotr_curso.
-- LOGIN sem senha definida: provisionar credenciais fora deste repositório
-- antes de conexões reais; SET ROLE testa a autorização sem senhas.
CREATE ROLE lotr_admin LOGIN;
CREATE ROLE lotr_analista LOGIN;
CREATE ROLE lotr_app LOGIN;

REVOKE CONNECT ON DATABASE lotr_curso FROM PUBLIC;
REVOKE ALL ON TABLE personagem, inventario FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;
REVOKE CREATE, USAGE ON SCHEMA public FROM PUBLIC;
GRANT CONNECT ON DATABASE lotr_curso TO lotr_admin, lotr_analista, lotr_app;
GRANT USAGE ON SCHEMA public TO lotr_admin, lotr_analista, lotr_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON personagem, inventario TO lotr_admin;
GRANT SELECT ON personagem, inventario TO lotr_analista;
-- API existente tem CRUD de personagem; para inventário só leitura e baixa/reabastecimento.
GRANT SELECT, INSERT, UPDATE, DELETE ON personagem TO lotr_app;
GRANT SELECT, INSERT, UPDATE ON inventario TO lotr_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO lotr_admin, lotr_app;

-- Espera-se 42501 (insufficient_privilege), sem remover dados nem abortar o script.
SET ROLE lotr_analista;
DO $teste$
BEGIN
    BEGIN
        DELETE FROM personagem WHERE id = 1;
        RAISE EXCEPTION 'FALHA: analista conseguiu executar DELETE';
    EXCEPTION WHEN insufficient_privilege THEN
        RAISE NOTICE 'OK: DELETE negado ao analista (SQLSTATE 42501)';
    END;
END
$teste$;
SELECT count(*) AS leitura_permitida FROM personagem;
RESET ROLE;

DO $teste$
BEGIN
    IF (SELECT count(*) FROM personagem) <> 5 THEN
        RAISE EXCEPTION 'DELETE de teste alterou os dados';
    END IF;
END
$teste$;
