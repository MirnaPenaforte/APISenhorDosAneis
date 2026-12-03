-- Dados fictícios de demonstração (não representam fatos canônicos).
-- IDs explícitos facilitam a apresentação; sincronizar as sequências identity.
INSERT INTO personagem (id, nome, idade, vivo, melhor_feito, foto_url) VALUES
 (1, 'Personagem Exemplo A', 30, true, 'Concluiu uma missão de treino', NULL),
 (2, 'Personagem Exemplo B', NULL, true, NULL, NULL),
 (3, 'Personagem Exemplo C', 45, false, 'Protegeu seu grupo', NULL),
 (4, 'Personagem Exemplo D', 22, true, NULL, NULL),
 (5, 'Personagem Exemplo E', NULL, true, 'Mapeou um caminho', NULL);

INSERT INTO inventario (id_item, id_personagem, nome_item, quantidade) VALUES
 (1, 1, 'Corda de treino', 10),
 (2, 2, 'Mapa de papel', 3),
 (3, 3, 'Cantil', 5),
 (4, 4, 'Capa', 2),
 (5, 5, 'Lanterna', 4);

SELECT setval(pg_get_serial_sequence('personagem', 'id'), (SELECT max(id) FROM personagem));
SELECT setval(pg_get_serial_sequence('inventario', 'id_item'), (SELECT max(id_item) FROM inventario));
