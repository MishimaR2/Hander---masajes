package com.example.hander.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SesionMasaje {

    private String codigo;
    private Cliente cliente;
    private ServicioMasaje servicio;
    private LocalDateTime fechaHora;
    private int cantidadSesiones;
    private EstadoSesion estado;
    private String observaciones;

    public SesionMasaje(String codigo, Cliente cliente, ServicioMasaje servicio,
                        LocalDateTime fechaHora, int cantidadSesiones,
                        EstadoSesion estado, String observaciones) throws DatoInvalidoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatoInvalidoException("El código de la sesión es obligatorio.");
        }
        if (cliente == null) {
            throw new DatoInvalidoException("Debes seleccionar un cliente.");
        }
        if (servicio == null) {
            throw new DatoInvalidoException("Debes seleccionar un servicio de masaje.");
        }
        if (fechaHora == null) {
            throw new DatoInvalidoException("Debes indicar fecha y hora.");
        }
        if (cantidadSesiones < servicio.getSesionesMinimas()) {
            throw new DatoInvalidoException(
                    "Para " + servicio.getTipoMasaje() + " el mínimo es de "
                            + servicio.getSesionesMinimas() + " sesiones."
            );
        }
        if (estado == null) {
            throw new DatoInvalidoException("El estado es obligatorio.");
        }

        this.codigo = codigo.trim().toUpperCase();
        this.cliente = cliente;
        this.servicio = servicio;
        this.fechaHora = fechaHora;
        this.cantidadSesiones = cantidadSesiones;
        this.estado = estado;
        this.observaciones = (observaciones == null) ? "" : observaciones.trim();
    }

    public double calcularTotal() {
        return servicio.getPrecio() * cantidadSesiones;
    }

    public String getFechaHoraFormateada() {
        return fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String generarComprobante() {
        return "HÄNDER — COMPROBANTE DE ATENCIÓN\n"
                + "Código: " + codigo + "\n"
                + "Fecha/Hora: " + getFechaHoraFormateada() + "\n"
                + "Cliente: " + cliente.getNombre() + " (" + cliente.getRut() + ")\n"
                + "Servicio: " + servicio.getTipoMasaje() + " — " + servicio.getZona() + "\n"
                + "Duración: " + servicio.getDuracionFormateada() + "\n"
                + "Cantidad de sesiones: " + cantidadSesiones + "\n"
                + "Estado: " + estado.name() + "\n"
                + "Total: $" + String.format("%,.0f", calcularTotal())
                + (observaciones.isEmpty() ? "" : "\nObservaciones: " + observaciones);
    }

    public String getCodigo() { return codigo; }
    public Cliente getCliente() { return cliente; }
    public ServicioMasaje getServicio() { return servicio; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public int getCantidadSesiones() { return cantidadSesiones; }
    public EstadoSesion getEstado() { return estado; }
    public String getObservaciones() { return observaciones; }
}