-- Baixa de estoque com guarda contra saldo insuficiente; id_item=1 começa em 10.
BEGIN;
UPDATE inventario SET quantidade = quantidade - 2
WHERE id_item = 1 AND quantidade >= 2;
DO $teste$
BEGIN
    IF (SELECT quantidade FROM inventario WHERE id_item = 1) <> 8 THEN
        RAISE EXCEPTION 'Baixa não aplicada; operação cancelada';
    END IF;
END
$teste$;
COMMIT;

DO $teste$
BEGIN
    IF (SELECT quantidade FROM inventario WHERE id_item = 1) <> 8 THEN
        RAISE EXCEPTION 'COMMIT não persistiu';
    END IF;
    RAISE NOTICE 'OK: COMMIT persistiu quantidade 8';
END
$teste$;

-- Simulação de falha: 999 unidades indisponíveis; a guarda afeta zero linhas.
-- Um ajuste provisório na mesma transação prova que o ROLLBACK desfaz escrita.
BEGIN;
UPDATE inventario SET quantidade = quantidade + 1 WHERE id_item = 1;
UPDATE inventario SET quantidade = quantidade - 999
WHERE id_item = 1 AND quantidade >= 999;
DO $teste$
BEGIN
    IF (SELECT quantidade FROM inventario WHERE id_item = 1) <> 9 THEN
        RAISE EXCEPTION 'Estoque insuficiente não foi preservado';
    END IF;
    RAISE NOTICE 'OK: baixa de 999 recusada (saldo insuficiente)';
END
$teste$;
ROLLBACK;

DO $teste$
BEGIN
    IF (SELECT quantidade FROM inventario WHERE id_item = 1) <> 8 THEN
        RAISE EXCEPTION 'ROLLBACK não restaurou o saldo confirmado';
    END IF;
    IF (SELECT count(*) FROM personagem) < 5 OR
       (SELECT count(*) FROM inventario) < 5 THEN
        RAISE EXCEPTION 'Quantidade mínima de linhas não atendida';
    END IF;
    RAISE NOTICE 'OK: ROLLBACK restaurou quantidade 8; ambas tabelas têm >= 5 linhas';
END
$teste$;
SELECT p.nome, i.nome_item, i.quantidade
FROM inventario i JOIN personagem p ON p.id = i.id_personagem
WHERE i.id_item = 1;
