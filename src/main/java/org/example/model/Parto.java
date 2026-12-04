package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "parto")
public class Parto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "cobertura_id", nullable = false, unique = true)
    private Cobertura cobertura;
    @Column(name = "data_parto", nullable = false)
    private LocalDate dataParto;
    @Enumerated(EnumType.STRING) @Column(name = "tipo_parto", nullable = false)
    private TipoParto tipoParto;
    @Column
    private String observacoes;
    @ManyToOne @JoinColumn(name = "bezerro_id")
    private Animal bezerro;

    public Long getId() { return id; }
    public Cobertura getCobertura() { return cobertura; }
    public void setCobertura(Cobertura cobertura) { this.cobertura = cobertura; }
    public LocalDate getDataParto() { return dataParto; }
    public void setDataParto(LocalDate dataParto) { this.dataParto = dataParto; }
    public TipoParto getTipoParto() { return tipoParto; }
    public void setTipoParto(TipoParto tipoParto) { this.tipoParto = tipoParto; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public Animal getBezerro() { return bezerro; }
    public void setBezerro(Animal bezerro) { this.bezerro = bezerro; }
}
