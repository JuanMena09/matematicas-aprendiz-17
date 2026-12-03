package co.sena.adso.servicio17proporciones.exception;

public class ContratoException extends RuntimeException {

    private final String codigo;

    public ContratoException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}