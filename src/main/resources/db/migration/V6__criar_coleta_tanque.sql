CREATE TABLE coleta_tanque (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_coleta DATE NOT NULL UNIQUE,
    litros_dia DECIMAL(10,2) NOT NULL,
    observacao VARCHAR(255),
    CHECK (litros_dia > 0)
);

INSERT INTO configuracao (chave, valor)
VALUES ('preco_litro_coleta', '2.15');
