-- Vinculo oficial Morador <-> Convidado ("Convidados Oficiais" do morador).
-- Base do fluxo futuro de convites/aprovacoes entre eles.
CREATE TABLE morador_convidado (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    morador_id   BIGINT      NOT NULL,
    convidado_id BIGINT      NOT NULL,
    ativo        TINYINT(1)  NOT NULL DEFAULT 1,
    criado_em    DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_morador_convidado UNIQUE (morador_id, convidado_id),
    CONSTRAINT fk_mc_morador   FOREIGN KEY (morador_id)   REFERENCES usuario (id),
    CONSTRAINT fk_mc_convidado FOREIGN KEY (convidado_id) REFERENCES usuario (id),
    CONSTRAINT ck_mc_pessoas_distintas CHECK (morador_id <> convidado_id)
) ENGINE = InnoDB;

CREATE INDEX idx_mc_convidado ON morador_convidado (convidado_id);
