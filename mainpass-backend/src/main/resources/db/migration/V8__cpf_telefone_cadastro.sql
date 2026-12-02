-- CPF e telefone passam a ser obrigatorios no cadastro (regra aplicada na API) e gravados SOMENTE com digitos.
-- As colunas ja existem (V5). Aqui: normaliza o que ja esta gravado e garante a unicidade do CPF.

-- 1) Normaliza dados antigos (ex.: 123.456.789-09 -> 12345678909; "(11) 98765-4321" -> 11987654321)
UPDATE usuario SET cpf = REGEXP_REPLACE(cpf, '[^0-9]', '')           WHERE cpf IS NOT NULL      AND cpf REGEXP '[^0-9]';
UPDATE usuario SET telefone = REGEXP_REPLACE(telefone, '[^0-9]', '') WHERE telefone IS NOT NULL AND telefone REGEXP '[^0-9]';
-- string vazia nao pode competir na UNIQUE: vira NULL
UPDATE usuario SET cpf = NULL      WHERE cpf = '';
UPDATE usuario SET telefone = NULL WHERE telefone = '';

-- 2) Garante um indice UNIQUE em cpf (varios NULL continuam permitidos).
--    Se existirem CPFs duplicados depois da normalizacao, o ALTER falha: resolva os duplicados e rode de novo.
SET @existe := (SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'usuario'
                  AND column_name = 'cpf' AND non_unique = 0 AND seq_in_index = 1);
SET @ddl := IF(@existe = 0, 'ALTER TABLE usuario ADD CONSTRAINT uk_usuario_cpf UNIQUE (cpf)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
