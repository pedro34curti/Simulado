package br.com.senai.reservasalas.exception;

// HTTP 404 - sala ou reserva não existe
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
