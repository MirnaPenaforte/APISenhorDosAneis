-- Comparação do plano antes/depois; conjunto pequeno normalmente prefere seq scan.
-- A desativação temporária de seqscan demonstra disponibilidade do índice,
-- NÃO é uma configuração recomendada para produção.
SET enable_seqscan = off;
EXPLAIN SELECT id, nome FROM personagem WHERE nome = 'Personagem Exemplo A';
EXPLAIN SELECT id_item, quantidade FROM inventario
 WHERE id_personagem = 1 AND quantidade > 0 ORDER BY quantidade DESC;

-- UNIQUE(nome) já cria índice B-tree; índice simples adicional para filtros por vida.
CREATE INDEX idx_personagem_vivo ON personagem (vivo);
-- Apoia consultas de itens disponíveis por personagem ordenados por quantidade.
CREATE INDEX idx_inventario_personagem_quantidade
 ON inventario (id_personagem, quantidade DESC);
ANALYZE personagem;
ANALYZE inventario;
EXPLAIN SELECT id, nome FROM personagem WHERE nome = 'Personagem Exemplo A';
EXPLAIN SELECT id_item, quantidade FROM inventario
 WHERE id_personagem = 1 AND quantidade > 0 ORDER BY quantidade DESC;
EXPLAIN SELECT id, nome FROM personagem WHERE vivo = true;
RESET enable_seqscan;
