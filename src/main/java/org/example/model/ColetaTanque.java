package org.example.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "coleta_tanque", uniqueConstraints = @UniqueConstraint(
        name = "uk_coleta_animal_data_turno", columnNames = {"animal_id", "data_coleta", "turno"}
))
public class ColetaTanque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_coleta", nullable = false)
    private LocalDate dataColeta;

    @Enumerated(EnumType.STRING)
    @Column(name = "turno", nullable = false, length = 10)
    private TurnoColeta turno;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "animal_id")
    private Animal animal;

    @Column(name = "litros_dia", nullable = false, precision = 10, scale = 2)
    private BigDecimal litrosDia;

    @Column(length = 255)
    private String observacao;

    public ColetaTanque() {}

    public Long getId() { return id; }
    public LocalDate getDataColeta() { return dataColeta; }
    public void setDataColeta(LocalDate dataColeta) { this.dataColeta = dataColeta; }
    public TurnoColeta getTurno() { return turno; }
    public void setTurno(TurnoColeta turno) { this.turno = turno; }
    public Animal getAnimal() { return animal; }
    public void setAnimal(Animal animal) { this.animal = animal; }
    public BigDecimal getLitrosDia() { return litrosDia; }
    public void setLitrosDia(BigDecimal litrosDia) { this.litrosDia = litrosDia; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
