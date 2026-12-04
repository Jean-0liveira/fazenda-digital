CREATE TABLE despesa (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_lancamento DATE NOT NULL,
    categoria VARCHAR(40) NOT NULL,
    descricao VARCHAR(200),
    valor DECIMAL(12, 2) NOT NULL,
    rateio_geral BOOLEAN NOT NULL DEFAULT 0,
    animal_id INTEGER,
    FOREIGN KEY (animal_id) REFERENCES animal(id)
);

CREATE TABLE apropriacao_custo (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    despesa_id INTEGER NOT NULL,
    animal_id INTEGER NOT NULL,
    valor DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (despesa_id) REFERENCES despesa(id),
    FOREIGN KEY (animal_id) REFERENCES animal(id)
);

CREATE INDEX idx_despesa_data ON despesa(data_lancamento);
CREATE INDEX idx_apropriacao_despesa ON apropriacao_custo(despesa_id);
