package br.com.senai.reservasalas.exception;

// HTTP 422 - dado válido, mas fere regra de negócio (sala inativa, capacidade)
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
