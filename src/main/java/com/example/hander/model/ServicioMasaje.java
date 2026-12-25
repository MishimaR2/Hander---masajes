package com.example.hander.model;

public class ServicioMasaje {

    private int idServicio;
    private String tipoMasaje;
    private String zona;
    private int duracionMinutos;
    private double precio;
    private boolean esPaquete;
    private int sesionesMinimas;

    public ServicioMasaje(int idServicio, String tipoMasaje, String zona,
                          int duracionMinutos, double precio,
                          boolean esPaquete, int sesionesMinimas) throws DatoInvalidoException {
        if (tipoMasaje == null || tipoMasaje.trim().isEmpty()) {
            throw new DatoInvalidoException("El tipo de masaje no puede estar vacío.");
        }
        if (zona == null || zona.trim().isEmpty()) {
            throw new DatoInvalidoException("La zona del masaje no puede estar vacía.");
        }
        if (duracionMinutos <= 0) {
            throw new DatoInvalidoException("La duración debe ser mayor a 0 minutos.");
        }
        if (precio < 0) {
            throw new DatoInvalidoException("El precio no puede ser negativo.");
        }
        if (sesionesMinimas < 1) {
            throw new DatoInvalidoException("El mínimo de sesiones debe ser al menos 1.");
        }

        this.idServicio = idServicio;
        this.tipoMasaje = tipoMasaje.trim();
        this.zona = zona.trim();
        this.duracionMinutos = duracionMinutos;
        this.precio = precio;
        this.esPaquete = esPaquete;
        this.sesionesMinimas = sesionesMinimas;
    }

    public int getIdServicio() { return idServicio; }
    public String getTipoMasaje() { return tipoMasaje; }
    public String getZona() { return zona; }
    public int getDuracionMinutos() { return duracionMinutos; }
    public double getPrecio() { return precio; }
    public boolean isEsPaquete() { return esPaquete; }
    public int getSesionesMinimas() { return sesionesMinimas; }

    public String getDuracionFormateada() {
        int horas = duracionMinutos / 60;
        int minutos = duracionMinutos % 60;
        if (horas > 0 && minutos > 0) {
            return horas + "h " + minutos + " min";
        } else if (horas > 0) {
            return horas + "h";
        }
        return minutos + " min";
    }

    @Override
    public String toString() {
        String sufijo = esPaquete ? " c/u" : "";
        return zona + " — " + getDuracionFormateada() + " ($" + String.format("%,.0f", precio) + sufijo + ")";
    }
}