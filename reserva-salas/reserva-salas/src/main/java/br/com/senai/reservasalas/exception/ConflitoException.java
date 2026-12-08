package br.com.senai.reservasalas.exception;

// HTTP 409 - choca com o estado atual (conflito de horário, cancelar de novo)
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
