CREATE TABLE parto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cobertura_id INTEGER NOT NULL UNIQUE,
    data_parto DATE NOT NULL,
    tipo_parto VARCHAR(30) NOT NULL,
    observacoes TEXT,
    bezerro_id INTEGER,
    FOREIGN KEY (cobertura_id) REFERENCES cobertura(id),
    FOREIGN KEY (bezerro_id) REFERENCES animal(id)
);

ALTER TABLE animal ADD COLUMN mae_id INTEGER REFERENCES animal(id);
