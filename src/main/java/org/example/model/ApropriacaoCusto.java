package org.example.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "apropriacao_custo")
public class ApropriacaoCusto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "despesa_id", nullable = false)
    private Despesa despesa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    public ApropriacaoCusto() { }
    public ApropriacaoCusto(Despesa despesa, Animal animal, BigDecimal valor) {
        this.despesa = despesa; this.animal = animal; this.valor = valor;
    }
    public Long getId() { return id; }
    public Despesa getDespesa() { return despesa; }
    public Animal getAnimal() { return animal; }
    public BigDecimal getValor() { return valor; }
}
