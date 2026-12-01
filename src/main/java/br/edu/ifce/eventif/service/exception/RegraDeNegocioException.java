package br.edu.ifce.eventif.service.exception;

// Exceção de domínio lançada quando uma regra de negócio (RN03–RN07) é violada, com mensagem amigável para a tela
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String message) {
        super(message);
    }
}
