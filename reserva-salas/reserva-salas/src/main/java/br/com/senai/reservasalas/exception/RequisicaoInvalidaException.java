package br.com.senai.reservasalas.exception;

// HTTP 400 - dado inválido que a Bean Validation não pega sozinha (período)
public class RequisicaoInvalidaException extends RuntimeException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
