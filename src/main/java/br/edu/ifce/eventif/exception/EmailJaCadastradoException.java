package br.edu.ifce.eventif.exception;

// Exceção de negócio da RN01: já existe usuário cadastrado com o e-mail informado
public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException(String email) {
        super("Já existe uma conta cadastrada com o e-mail " + email + ".");
    }
}
