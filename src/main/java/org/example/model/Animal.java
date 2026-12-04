package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "animal",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_animal_nome", columnNames = "nome"),
                @UniqueConstraint(name = "uk_animal_brinco", columnNames = "brinco")
        }
)
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column
    private String brinco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sexo sexo;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAnimal status;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_lactacao", nullable = false)
    private StatusLactacao statusLactacao = StatusLactacao.NAO_SE_APLICA;

    @ManyToOne
    @JoinColumn(name = "mae_id")
    private Animal mae;

    public Animal() {
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getBrinco() {
        return brinco;
    }

    public void setBrinco(String brinco) {
        this.brinco = brinco;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public StatusAnimal getStatus() {
        return status;
    }

    public void setStatus(StatusAnimal status) {
        this.status = status;
    }

    public StatusLactacao getStatusLactacao() {return statusLactacao;}

    public void setStatusLactacao(StatusLactacao statusLactacao) {this.statusLactacao = statusLactacao;}

    public Animal getMae() { return mae; }

    public void setMae(Animal mae) { this.mae = mae; }
}
