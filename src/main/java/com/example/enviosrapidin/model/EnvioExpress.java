package com.example.enviosrapidin.model;

public class EnvioExpress extends Envio {
    private boolean requiereFirma;
    private double recargoUrgencia;

    public EnvioExpress(String codigo, Cliente cliente, String ciudadDestino, double costoBase,
                        EstadoEnvio estado, boolean requiereFirma, double recargoUrgencia) throws DatoInvalidoException {
        super(codigo, cliente, ciudadDestino, costoBase, estado);
        this.requiereFirma = requiereFirma;
        setRecargoUrgencia(recargoUrgencia);
    }

    @Override
    public double calcularCostoTotal() {
        double extraFirma = 0.0;
        if (requiereFirma) {
            extraFirma = 2500.0;
        }
        return getCostoBase() + recargoUrgencia + extraFirma;
    }

    @Override
    public String getTipo() {
        return "Express"; //muestra el tipo de envio en el programa
    }


    @Override
    public String generarResumenEtiqueta() {
        String textoFirma = "Sin Firma";
        if (requiereFirma) {
            textoFirma = "Con Firma";
        }
        return "[EXPRESS] " + getCodigo() + " | Destino: " + getCiudadDestino() +
                " | Cliente: " + getCliente().getNombre() + " | " + textoFirma;
    }

    public boolean isRequiereFirma() {
        return requiereFirma;
    }

    public void setRequiereFirma(boolean requiereFirma) {
        this.requiereFirma = requiereFirma;
    }

    public double getRecargoUrgencia() {
        return recargoUrgencia;
    }

    public void setRecargoUrgencia(double recargoUrgencia) throws DatoInvalidoException {
        if (recargoUrgencia < 2000 || recargoUrgencia > 15000) {
            throw new DatoInvalidoException("El recargo de urgencia debe estar entre $2.000 y $15.000.");
        }
        this.recargoUrgencia = recargoUrgencia;
    }
}