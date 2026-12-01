package br.edu.ifce.eventif.service.exception;

// Exceção de domínio lançada quando uma entidade solicitada (evento, atividade, inscrição ou usuário) não existe
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String message) {
        super(message);
    }
}
