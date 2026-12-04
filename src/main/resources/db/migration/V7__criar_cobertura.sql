CREATE TABLE cobertura (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    animal_id INTEGER NOT NULL,
    data_cobertura DATE NOT NULL,
    tipo_cobertura VARCHAR(40) NOT NULL,
    status_gestacao VARCHAR(20) NOT NULL,
    FOREIGN KEY (animal_id) REFERENCES animal(id)
);
