CREATE TABLE venda_leite(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_venda DATE NOT NULL,
    cliente VARCHAR(100),
    litros DECIMAL(10,2) NOT NULL,
    preco_por_litro DECIMAL(10,2) NOT NULL,
    valor_total DECIMAL(10,2) NOT NULL
);