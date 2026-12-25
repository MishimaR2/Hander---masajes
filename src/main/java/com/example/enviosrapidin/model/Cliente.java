package com.example.enviosrapidin.model;

public class Cliente {
    private int idCliente;
    private String rut;
    private String nombre;
    private String telefono;


    public Cliente(int idCliente, String rut, String nombre, String telefono) throws DatoInvalidoException {
        this.idCliente = idCliente;
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public Cliente(String rut, String nombre, String telefono) throws DatoInvalidoException {
        this(0, rut, nombre, telefono);
    }

    public int getIdCliente() {
        return idCliente;}

    public void setIdCliente(int idCliente)
    {
        this.idCliente = idCliente;
    }
    public String getRut() {
        return rut;
    }
    public void setRut(String rut) throws DatoInvalidoException {
       //validacion rut
        if (rut == null || rut.trim().isEmpty()) {
            throw new DatoInvalidoException("El RUT del cliente es obligatorio.");
        }

        String rutval = rut.trim().toUpperCase();

        // Validar longitud mínima
        if (rutval.length() < 3) {
            throw new DatoInvalidoException("El RUT es demasiado corto.");
        }

        // Obtener los dos últimos caracteres
        char penultimo = rutval.charAt(rutval.length() - 2);
        char ultimo = rutval.charAt(rutval.length() - 1);

        // Validar que el penúltimo carácter sea un guion
        if (penultimo != '-') {
            throw new DatoInvalidoException("El RUT debe contener un guion.");
        }

        // Validar que el último carácter sea un número o K
        if (!Character.isDigit(ultimo) && ultimo != 'K') {
            throw new DatoInvalidoException("El dígito verificador debe ser un número o K.");
        }

        this.rut = rutval;

    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws DatoInvalidoException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws DatoInvalidoException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new DatoInvalidoException("El teléfono del cliente es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}