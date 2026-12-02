CREATE TABLE chat_mensagem (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    morador_id   BIGINT       NOT NULL,
    convidado_id BIGINT       NOT NULL,
    remetente_id BIGINT       NOT NULL,
    texto        VARCHAR(500) NOT NULL,
    lida         BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em    TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_chat_morador   FOREIGN KEY (morador_id)   REFERENCES usuario (id),
    CONSTRAINT fk_chat_convidado FOREIGN KEY (convidado_id) REFERENCES usuario (id),
    INDEX idx_chat_par (morador_id, convidado_id, id)
);
