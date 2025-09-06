package br.edu.tp3.exceptions;

public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException() {
        super("Cliente não encontrado.");
    }
}
