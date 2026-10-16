
    package org.example.model;

    import jakarta.persistence.*;

    @Entity
    @Table(name = "configuracao")
    public class Configuracao {

        @Id
        @Column(length = 100)
        private String chave;

        @Column(nullable = false, length = 255)
        private String valor;

        public Configuracao() {
        }

        public String getChave() {
            return chave;
        }

        public void setChave(String chave) {
            this.chave = chave;
        }

        public String getValor() {
            return valor;
        }

        public void setValor(String valor) {
            this.valor = valor;
        }
    }
