CREATE TABLE medicao_leite (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    animal_id INTEGER NOT NULL,
    mes INTEGER NOT NULL,
    ano INTEGER NOT NULL,
    litros DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (animal_id) REFERENCES animal(id),
    UNIQUE (animal_id, mes, ano),
    CHECK (mes BETWEEN 1 AND 12),
    CHECK (litros > 0)
);