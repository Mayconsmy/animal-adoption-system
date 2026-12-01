package br.edu.ufersa.aps.adocao.domain.exception;

public class RegraNegocioException extends RuntimeException {
    private final String codigoRegra;

    public RegraNegocioException(String codigoRegra, String message) {
        super(message);
        this.codigoRegra = codigoRegra;
    }

    public RegraNegocioException(String message) {
        super(message);
        this.codigoRegra = "RN";
    }

    public String getCodigoRegra() {
        return codigoRegra;
    }
}
