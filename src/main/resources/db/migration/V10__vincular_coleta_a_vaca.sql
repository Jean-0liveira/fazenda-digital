CREATE TABLE coleta_tanque_nova (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_coleta DATE NOT NULL,
    turno VARCHAR(10) NOT NULL CHECK (turno IN ('MANHA', 'TARDE')),
    animal_id INTEGER,
    litros_dia DECIMAL(10,2) NOT NULL,
    observacao VARCHAR(255),
    CHECK (litros_dia > 0),
    FOREIGN KEY (animal_id) REFERENCES animal(id),
    UNIQUE (animal_id, data_coleta, turno)
);

INSERT INTO coleta_tanque_nova (id, data_coleta, turno, litros_dia, observacao)
SELECT id, data_coleta, turno, litros_dia, observacao
FROM coleta_tanque;

DROP TABLE coleta_tanque;
ALTER TABLE coleta_tanque_nova RENAME TO coleta_tanque;
