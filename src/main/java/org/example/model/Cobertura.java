package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "cobertura")
public class Cobertura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @Column(name = "data_cobertura", nullable = false)
    private LocalDate dataCobertura;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cobertura", nullable = false)
    private TipoCobertura tipoCobertura;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_gestacao", nullable = false)
    private StatusGestacao statusGestacao;

    public Cobertura() {}

    public Long getId() { return id; }
    public Animal getAnimal() { return animal; }
    public void setAnimal(Animal animal) { this.animal = animal; }
    public LocalDate getDataCobertura() { return dataCobertura; }
    public void setDataCobertura(LocalDate dataCobertura) { this.dataCobertura = dataCobertura; }
    public TipoCobertura getTipoCobertura() { return tipoCobertura; }
    public void setTipoCobertura(TipoCobertura tipoCobertura) { this.tipoCobertura = tipoCobertura; }
    public StatusGestacao getStatusGestacao() { return statusGestacao; }
    public void setStatusGestacao(StatusGestacao statusGestacao) { this.statusGestacao = statusGestacao; }
}
