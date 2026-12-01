package com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "tipos_prestamo")
public class TipoPrestamoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "tasa_interes_anual", nullable = false, precision = 6, scale = 2)
    private BigDecimal tasaInteresAnual;

    @Column(name = "monto_minimo", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoMinimo;

    @Column(name = "monto_maximo", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoMaximo;

    @Column(name = "plazo_minimo_meses", nullable = false)
    private Integer plazoMinimoMeses;

    @Column(name = "plazo_maximo_meses", nullable = false)
    private Integer plazoMaximoMeses;

    @Column(nullable = false)
    private boolean activo;

    public TipoPrestamoEntity() {
    }

    public TipoPrestamoEntity(
            Long id,
            String codigo,
            String nombre,
            BigDecimal tasaInteresAnual,
            BigDecimal montoMinimo,
            BigDecimal montoMaximo,
            Integer plazoMinimoMeses,
            Integer plazoMaximoMeses,
            boolean activo
    ) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.tasaInteresAnual = tasaInteresAnual;
        this.montoMinimo = montoMinimo;
        this.montoMaximo = montoMaximo;
        this.plazoMinimoMeses = plazoMinimoMeses;
        this.plazoMaximoMeses = plazoMaximoMeses;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getTasaInteresAnual() {
        return tasaInteresAnual;
    }

    public void setTasaInteresAnual(BigDecimal tasaInteresAnual) {
        this.tasaInteresAnual = tasaInteresAnual;
    }

    public BigDecimal getMontoMinimo() {
        return montoMinimo;
    }

    public void setMontoMinimo(BigDecimal montoMinimo) {
        this.montoMinimo = montoMinimo;
    }

    public BigDecimal getMontoMaximo() {
        return montoMaximo;
    }

    public void setMontoMaximo(BigDecimal montoMaximo) {
        this.montoMaximo = montoMaximo;
    }

    public Integer getPlazoMinimoMeses() {
        return plazoMinimoMeses;
    }

    public void setPlazoMinimoMeses(Integer plazoMinimoMeses) {
        this.plazoMinimoMeses = plazoMinimoMeses;
    }

    public Integer getPlazoMaximoMeses() {
        return plazoMaximoMeses;
    }

    public void setPlazoMaximoMeses(Integer plazoMaximoMeses) {
        this.plazoMaximoMeses = plazoMaximoMeses;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
