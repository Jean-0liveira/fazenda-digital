CREATE TABLE configuracao
(
    chave VARCHAR(100) PRIMARY KEY,
    valor VARCHAR(255) NOT NULL
);

INSERT INTO configuracao (chave,valor)
VALUES('preco_por_litro','2.50');