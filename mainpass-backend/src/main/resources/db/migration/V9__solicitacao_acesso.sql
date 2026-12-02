-- Fila de solicitacoes dos convidados para o MORADOR (novo acesso ou renovacao de um convite).
-- O morador aprova (podendo editar janela/ambiente), recusa, e o convite gerado segue para a portaria.
CREATE TABLE solicitacao_acesso (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    tipo               VARCHAR(12)  NOT NULL,                    -- ACESSO | RENOVACAO
    status             VARCHAR(12)  NOT NULL DEFAULT 'PENDENTE', -- PENDENTE | APROVADA | RECUSADA
    morador_id         BIGINT       NOT NULL,
    convidado_id       BIGINT       NOT NULL,
    convite_id         BIGINT       NULL,                        -- RENOVACAO: convite a renovar
    ambiente_id        BIGINT       NULL,
    data_inicio        DATETIME(6)  NULL,
    data_fim           DATETIME(6)  NULL,
    motivo             VARCHAR(300) NULL,
    motivo_recusa      VARCHAR(255) NULL,
    convite_gerado_id  BIGINT       NULL,                        -- ACESSO aprovado: convite criado
    decidido_em        DATETIME(6)  NULL,
    criado_em          DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sol_morador   FOREIGN KEY (morador_id)        REFERENCES usuario (id),
    CONSTRAINT fk_sol_convidado FOREIGN KEY (convidado_id)      REFERENCES usuario (id),
    CONSTRAINT fk_sol_convite   FOREIGN KEY (convite_id)        REFERENCES convites (id),
    CONSTRAINT fk_sol_ambiente  FOREIGN KEY (ambiente_id)       REFERENCES ambiente (id),
    CONSTRAINT fk_sol_gerado    FOREIGN KEY (convite_gerado_id) REFERENCES convites (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_sol_morador_status ON solicitacao_acesso (morador_id, status, criado_em);
CREATE INDEX idx_sol_convidado      ON solicitacao_acesso (convidado_id, criado_em);
CREATE INDEX idx_sol_convite_status ON solicitacao_acesso (convite_id, status);
