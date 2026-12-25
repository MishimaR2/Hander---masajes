package com.example.enviosrapidin.model;


public abstract class Envio implements Trazable {
    private final String codigo;
    private Cliente cliente;
    private String ciudadDestino;
    private double costoBase;
    private EstadoEnvio estado;

    public Envio(String codigo, Cliente cliente, String ciudadDestino, double costoBase, EstadoEnvio estado)
            throws DatoInvalidoException {

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatoInvalidoException("El código es obligatorio.");
        }
        String CodVal = codigo.trim().toUpperCase();

        if (CodVal.length() != 8 || !CodVal.startsWith("ENV-")) {
            throw new DatoInvalidoException("El código debe tener formato ENV-0000 (ej: ENV-1005).");
        }

        String parteNumerica = CodVal.substring(4);
        try {
            int numero = Integer.parseInt(parteNumerica);
            if (numero < 0) {
                throw new DatoInvalidoException("Los últimos 4 caracteres deben ser números positivos.");
            }
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("Los últimos 4 caracteres del código deben ser números (ej: ENV-1005).");
        }

        this.codigo = CodVal;

        setCliente(cliente);
        setCiudadDestino(ciudadDestino);
        setCostoBase(costoBase);

        // C6: Si viene null al registrar, parte en el primer estado (REGISTRADO)
        //Si el envío ya tiene un estado, se mantiene, Si no tiene ninguno, se registra como REGISTRADO
        setEstado(estado != null ? estado : EstadoEnvio.REGISTRADO);

    }

    //Polimorfismo para las hijas
    public abstract double calcularCostoTotal();

    // rf2 (polimorfimso extra) para mostrar normal o express dependiendo de cual se elija(instance of, esto es mucho mejor)
        public abstract String getTipo();


    public String getCodigo() {

        return codigo;
    }
    public Cliente getCliente() {

        return cliente;
    }
    public void setCliente(Cliente cliente) throws DatoInvalidoException {
        if (cliente == null) {
            throw new DatoInvalidoException("Debe seleccionar o registrar un cliente.");
        }
        this.cliente = cliente;
    }

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public void setCiudadDestino(String ciudadDestino) throws DatoInvalidoException {
        if (ciudadDestino == null || ciudadDestino.trim().isEmpty()) {
            throw new DatoInvalidoException("La ciudad de destino es obligatoria.");
        }
        this.ciudadDestino = ciudadDestino.trim();
    }

    public double getCostoBase() {

        return costoBase;
    }

    public void setCostoBase(double costoBase) throws DatoInvalidoException {
        if (costoBase < 1000 || costoBase > 500000) {
            throw new DatoInvalidoException("El costo base debe estar entre $1.000 y $500.000.");
        }
        this.costoBase = costoBase;
    }

    public EstadoEnvio getEstado() {

        return estado;
    }

    public void setEstado(EstadoEnvio estado) throws DatoInvalidoException {
        if (estado == null) {
            throw new DatoInvalidoException("El estado del envío es obligatorio.");
        }
        this.estado = estado;
    }
}
