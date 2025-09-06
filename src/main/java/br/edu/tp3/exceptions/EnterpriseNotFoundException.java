package br.edu.tp3.exceptions;

public class EnterpriseNotFoundException extends Exception {
    public EnterpriseNotFoundException() {
        super("Não foi possível encontrar essa empresa.");
    }
}
