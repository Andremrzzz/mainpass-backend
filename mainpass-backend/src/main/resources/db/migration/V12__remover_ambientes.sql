-- Remove o conceito de AMBIENTE (o sistema controla apenas a portaria principal).
-- Nao altera migrations antigas. Seguro e idempotente: remove FKs, indices e a coluna ambiente_id
-- de QUALQUER tabela do schema atual que a possua (convites, solicitacao_acesso, permissoes_acesso,
-- registro(s)_acesso, ...) e, por fim, apaga as tabelas ambiente/ambientes.

DROP PROCEDURE IF EXISTS mp_remover_ambiente_id;

DELIMITER $$
CREATE PROCEDURE mp_remover_ambiente_id()
BEGIN
    DECLARE v_fim INT DEFAULT 0;
    DECLARE v_tabela VARCHAR(128);
    DECLARE v_fk VARCHAR(128);
    DECLARE v_idx VARCHAR(128);
    DECLARE c_tabelas CURSOR FOR
SELECT DISTINCT c.table_name FROM information_schema.columns c
                                      JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name = c.table_name AND t.table_type = 'BASE TABLE'
WHERE c.table_schema = DATABASE() AND c.column_name = 'ambiente_id';
DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fim = 1;

OPEN c_tabelas;
tabelas: LOOP
        FETCH c_tabelas INTO v_tabela;
        IF v_fim = 1 THEN LEAVE tabelas; END IF;

        -- 1) FKs que usam ambiente_id
        fks: BEGIN
            DECLARE v_fim_fk INT DEFAULT 0;
            DECLARE c_fks CURSOR FOR
SELECT DISTINCT constraint_name FROM information_schema.key_column_usage
WHERE table_schema = DATABASE() AND table_name = v_tabela AND column_name = 'ambiente_id'
  AND referenced_table_name IS NOT NULL;
DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fim_fk = 1;
OPEN c_fks;
LOOP
FETCH c_fks INTO v_fk;
                IF v_fim_fk = 1 THEN LEAVE fks; END IF;
                SET @sql = CONCAT('ALTER TABLE `', v_tabela, '` DROP FOREIGN KEY `', v_fk, '`');
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;
END LOOP;
CLOSE c_fks;
END fks;

        -- 1b) Indices compostos como (usuario_id, ambiente_id) (ex.: uk_perm_usuario_ambiente) tambem servem de
        --     apoio a FK da OUTRA coluna (usuario_id). O MySQL nao deixa dropa-los (erro 1553). Antes de dropar,
        --     cria um indice simples na coluna lider, se nenhum outro indice ja a cobrir.
        apoio: BEGIN
            DECLARE v_fim_ap INT DEFAULT 0;
            DECLARE v_col VARCHAR(128);
            DECLARE c_ap CURSOR FOR
SELECT DISTINCT s1.column_name FROM information_schema.statistics s1
WHERE s1.table_schema = DATABASE() AND s1.table_name = v_tabela
  AND s1.seq_in_index = 1 AND s1.column_name <> 'ambiente_id' AND s1.index_name <> 'PRIMARY'
  AND EXISTS (SELECT 1 FROM information_schema.statistics s2
              WHERE s2.table_schema = s1.table_schema AND s2.table_name = s1.table_name
                AND s2.index_name = s1.index_name AND s2.column_name = 'ambiente_id')
  AND NOT EXISTS (SELECT 1 FROM information_schema.statistics s3
                  WHERE s3.table_schema = s1.table_schema AND s3.table_name = s1.table_name
                    AND s3.seq_in_index = 1 AND s3.column_name = s1.column_name
                    AND NOT EXISTS (SELECT 1 FROM information_schema.statistics s4
                                    WHERE s4.table_schema = s3.table_schema AND s4.table_name = s3.table_name
                                      AND s4.index_name = s3.index_name AND s4.column_name = 'ambiente_id'));
DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fim_ap = 1;
OPEN c_ap;
LOOP
FETCH c_ap INTO v_col;
                IF v_fim_ap = 1 THEN LEAVE apoio; END IF;
                SET @sql = CONCAT('CREATE INDEX `mp_idx_', LEFT(v_tabela, 30), '_', LEFT(v_col, 20), '` ON `', v_tabela, '` (`', v_col, '`)');
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;
END LOOP;
CLOSE c_ap;
END apoio;

        -- 2) Indices que usam ambiente_id (inclusive compostos)
        idxs: BEGIN
            DECLARE v_fim_ix INT DEFAULT 0;
            DECLARE c_idx CURSOR FOR
SELECT DISTINCT index_name FROM information_schema.statistics
WHERE table_schema = DATABASE() AND table_name = v_tabela AND column_name = 'ambiente_id'
  AND index_name <> 'PRIMARY';
DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fim_ix = 1;
OPEN c_idx;
LOOP
FETCH c_idx INTO v_idx;
                IF v_fim_ix = 1 THEN LEAVE idxs; END IF;
                SET @sql = CONCAT('ALTER TABLE `', v_tabela, '` DROP INDEX `', v_idx, '`');
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;
END LOOP;
CLOSE c_idx;
END idxs;

        -- 3) A coluna
        SET @sql = CONCAT('ALTER TABLE `', v_tabela, '` DROP COLUMN `ambiente_id`');
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;
END LOOP;
CLOSE c_tabelas;
END$$
DELIMITER ;

CALL mp_remover_ambiente_id();
DROP PROCEDURE IF EXISTS mp_remover_ambiente_id;

-- As FKs que apontavam para as tabelas ja foram removidas acima.
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS ambientes;
DROP TABLE IF EXISTS ambiente;
SET FOREIGN_KEY_CHECKS = 1;
