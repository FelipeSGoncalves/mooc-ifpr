-- Recuperação de senha por e-mail

-- Um pedido por usuário: o novo substitui o anterior, e o usado é apagado
CREATE TABLE recuperacao_senha (
    usuario_id BIGINT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expira_em TIMESTAMPTZ NOT NULL
);

COMMENT ON COLUMN recuperacao_senha.token_hash IS 'SHA-256 do código enviado no link. O código em si não é guardado';

ALTER TABLE usuario ADD COLUMN senha_alterada_em TIMESTAMPTZ NULL;

COMMENT ON COLUMN usuario.senha_alterada_em IS 'Sessões abertas antes deste momento deixam de valer';
