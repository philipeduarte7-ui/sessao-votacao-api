CREATE TABLE IF NOT EXISTS pauta (
    id UUID PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT,
    data_criacao TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS sessao_votacao (
    id UUID PRIMARY KEY,
    pauta_id UUID NOT NULL,
    data_abertura TIMESTAMP NOT NULL,
    data_encerramento TIMESTAMP NOT NULL,
    encerrada BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_sessao_pauta FOREIGN KEY (pauta_id) REFERENCES pauta(id)
);

CREATE TABLE IF NOT EXISTS voto (
    id UUID PRIMARY KEY,
    sessao_votacao_id UUID NOT NULL,
    cpf_associado VARCHAR(11) NOT NULL,
    tipo_voto VARCHAR(3) NOT NULL,
    data_voto TIMESTAMP NOT NULL,
    CONSTRAINT fk_voto_sessao FOREIGN KEY (sessao_votacao_id) REFERENCES sessao_votacao(id),
    CONSTRAINT uk_voto_sessao_cpf UNIQUE (sessao_votacao_id, cpf_associado),
    CONSTRAINT chk_tipo_voto CHECK (tipo_voto IN ('SIM', 'NAO'))
);

CREATE INDEX IF NOT EXISTS idx_sessao_pauta ON sessao_votacao(pauta_id);
CREATE INDEX IF NOT EXISTS idx_voto_sessao ON voto(sessao_votacao_id);
CREATE INDEX IF NOT EXISTS idx_voto_cpf ON voto(cpf_associado);
