package com.example.enviosrapidin.model;

public class EnvioNormal extends Envio {
    private double pesoKg;
    private int diasEstimados;

    public EnvioNormal(String codigo, Cliente cliente, String ciudadDestino, double costoBase,
                       EstadoEnvio estado, double pesoKg, int diasEstimados) throws DatoInvalidoException {
        super(codigo, cliente, ciudadDestino, costoBase, estado);
        setPesoKg(pesoKg);
        setDiasEstimados(diasEstimados);
    }

    @Override
    public double calcularCostoTotal() {
        return getCostoBase() + (pesoKg * 1200.0);
    }

    @Override
    public String getTipo() {
        return "Normal";
    }

    @Override
    public String generarResumenEtiqueta() {
        return "[NORMAL] " + getCodigo() + " | Destino: " + getCiudadDestino() +
                " | Cliente: " + getCliente().getNombre() + " | Peso: " + pesoKg + " kg (" + diasEstimados + " días)";
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws DatoInvalidoException {
        if (pesoKg < 0.1 || pesoKg > 50.0) {
            throw new DatoInvalidoException("El peso en Envío Normal debe estar entre 0.1 y 50.0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public int getDiasEstimados() {
        return diasEstimados;
    }

    public void setDiasEstimados(int diasEstimados) throws DatoInvalidoException {
        if (diasEstimados < 2 || diasEstimados > 10) {
            throw new DatoInvalidoException("Los días estimados deben estar entre 2 y 10 días.");
        }
        this.diasEstimados = diasEstimados;
    }
}