CREATE TABLE animal (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nome VARCHAR(100) NOT NULL,
                        brinco VARCHAR(50),
                        categoria VARCHAR(20) NOT NULL,
                        sexo VARCHAR(10) NOT NULL,
                        data_nascimento DATE,
                        status VARCHAR(10) NOT NULL DEFAULT 'ATIVO'
);