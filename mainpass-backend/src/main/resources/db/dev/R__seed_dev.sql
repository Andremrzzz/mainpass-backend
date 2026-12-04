-- DADOS DE EXEMPLO (somente perfil dev). Migration repetivel: roda de novo se este arquivo mudar.
-- Logins:  admin@acesso.com / admin123  |  operador@acesso.com / operador123  |  usuario@acesso.com / usuario123

INSERT IGNORE INTO usuario (nome, email, senha_hash, perfil, ativo, criado_em) VALUES
('Administrador', 'admin@acesso.com',    '$2a$10$xLyfgp2M7lpyOeO1hUVTpuYrDzE6QJf2ZdCo2vaiVnaWXoiYKLlSC', 'ADMIN',    TRUE, UTC_TIMESTAMP(6)),
('Operador',      'operador@acesso.com', '$2a$10$626DNTIZdsYGuxfEcIl2HeQHhrEn.RMk/DJu9ZLjzhucE09uwTSQa', 'OPERADOR', TRUE, UTC_TIMESTAMP(6)),
('Usuario Teste', 'usuario@acesso.com',  '$2a$10$qQbOXkTmrtF84lIfSeIJkONLwCF.rlTR4ZfCWUA7ovzP1MpA/FRQq', 'USUARIO',  TRUE, UTC_TIMESTAMP(6));

INSERT IGNORE INTO permissao_acesso (usuario_id, valido_de, valido_ate, criado_em)
SELECT u.id, UTC_TIMESTAMP(6), NULL, UTC_TIMESTAMP(6)
FROM usuario u
WHERE u.email = 'usuario@acesso.com'
  AND NOT EXISTS (
    SELECT 1 FROM permissao_acesso p WHERE p.usuario_id = u.id
);