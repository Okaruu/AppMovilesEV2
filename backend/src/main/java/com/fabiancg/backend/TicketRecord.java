package com.fabiancg.backend;

import jakarta.persistence.*;

@Entity
@Table(name = "tickets")
public class TicketRecord {
    @Id
    private Long id;
    private String titulo;
    private String estado;
    private Integer solicitanteId;
    @Column(columnDefinition = "TEXT")
    private String datos;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getSolicitanteId() { return solicitanteId; }
    public void setSolicitanteId(Integer solicitanteId) { this.solicitanteId = solicitanteId; }
    public String getDatos() { return datos; }
    public void setDatos(String datos) { this.datos = datos; }
}