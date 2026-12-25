package com.example.hander.model;

public class Cliente {

    private int idCliente;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;
    private String ocupacion;
    private String hijos;

    // Antecedentes médicos
    private String enfermedades;
    private String lesiones;
    private String alergias;
    private String cirugias;
    private String implantes;
    private String farmacos;
    private boolean usaLentesContacto;

    public int getIdCliente() { return idCliente; }

    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public Cliente(String rut, String nombre, String telefono, String correo,
                   String ocupacion, String hijos,
                   String enfermedades, String lesiones, String alergias,
                   String cirugias, String implantes, String farmacos,
                   boolean usaLentesContacto) throws DatoInvalidoException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new DatoInvalidoException("El RUT es obligatorio.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre es obligatorio.");
        }
        this.rut = rut.trim();
        this.nombre = nombre.trim();
        this.telefono = telefono == null ? "" : telefono.trim();
        this.correo = correo == null ? "" : correo.trim();
        this.ocupacion = ocupacion == null ? "" : ocupacion.trim();
        this.hijos = hijos == null ? "" : hijos.trim();
        this.enfermedades = enfermedades == null ? "" : enfermedades.trim();
        this.lesiones = lesiones == null ? "" : lesiones.trim();
        this.alergias = alergias == null ? "" : alergias.trim();
        this.cirugias = cirugias == null ? "" : cirugias.trim();
        this.implantes = implantes == null ? "" : implantes.trim();
        this.farmacos = farmacos == null ? "" : farmacos.trim();
        this.usaLentesContacto = usaLentesContacto;
    }

    // Constructor compatible (4 parámetros)
    public Cliente(String rut, String nombre, String telefono, String correo)
            throws DatoInvalidoException {
        this(rut, nombre, telefono, correo, "", "", "", "", "", "", "", "", false);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getOcupacion() { return ocupacion; }
    public String getHijos() { return hijos; }
    public String getEnfermedades() { return enfermedades; }
    public String getLesiones() { return lesiones; }
    public String getAlergias() { return alergias; }
    public String getCirugias() { return cirugias; }
    public String getImplantes() { return implantes; }
    public String getFarmacos() { return farmacos; }
    public boolean isUsaLentesContacto() { return usaLentesContacto; }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}