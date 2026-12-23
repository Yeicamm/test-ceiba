package com.vidacruz.triage.infrastructure.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("pacientes")
public class PacienteEntity implements Persistable<UUID> {
    @Id
    private UUID id;
    @Column("nombre_completo")
    private String nombreCompleto;
    private int edad;
    @Column("frecuencia_cardiaca")
    private int frecuenciaCardiaca;
    @Column("presion_sistolica")
    private int presionSistolica;
    @Column("presion_diastolica")
    private int presionDiastolica;
    private int spo2;
    private double temperatura;
    private int dolor;
    private int gcs;
    @Column("queja_principal")
    private String quejaPrincipal;
    private String nivel;
    @Column("sla_minutos")
    private int slaMinutos;
    private String estado;
    private boolean escalado;
    @Column("fecha_registro")
    private Instant fechaRegistro;
    @Column("fecha_estado_actual")
    private Instant fechaEstadoActual;
    @Column("fecha_entrada_consulta")
    private Instant fechaEntradaConsulta;
    @Transient
    private boolean nuevo = true;

    @Override
    public UUID getId() { return id; }
    @Override
    public boolean isNew() { return nuevo; }
    public void marcarExistente() { this.nuevo = false; }

    public void setId(UUID id) { this.id = id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public int getFrecuenciaCardiaca() { return frecuenciaCardiaca; }
    public void setFrecuenciaCardiaca(int frecuenciaCardiaca) { this.frecuenciaCardiaca = frecuenciaCardiaca; }
    public int getPresionSistolica() { return presionSistolica; }
    public void setPresionSistolica(int presionSistolica) { this.presionSistolica = presionSistolica; }
    public int getPresionDiastolica() { return presionDiastolica; }
    public void setPresionDiastolica(int presionDiastolica) { this.presionDiastolica = presionDiastolica; }
    public int getSpo2() { return spo2; }
    public void setSpo2(int spo2) { this.spo2 = spo2; }
    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }
    public int getDolor() { return dolor; }
    public void setDolor(int dolor) { this.dolor = dolor; }
    public int getGcs() { return gcs; }
    public void setGcs(int gcs) { this.gcs = gcs; }
    public String getQuejaPrincipal() { return quejaPrincipal; }
    public void setQuejaPrincipal(String quejaPrincipal) { this.quejaPrincipal = quejaPrincipal; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getSlaMinutos() { return slaMinutos; }
    public void setSlaMinutos(int slaMinutos) { this.slaMinutos = slaMinutos; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean isEscalado() { return escalado; }
    public void setEscalado(boolean escalado) { this.escalado = escalado; }
    public Instant getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Instant fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public Instant getFechaEstadoActual() { return fechaEstadoActual; }
    public void setFechaEstadoActual(Instant fechaEstadoActual) { this.fechaEstadoActual = fechaEstadoActual; }
    public Instant getFechaEntradaConsulta() { return fechaEntradaConsulta; }
    public void setFechaEntradaConsulta(Instant fechaEntradaConsulta) { this.fechaEntradaConsulta = fechaEntradaConsulta; }
}
