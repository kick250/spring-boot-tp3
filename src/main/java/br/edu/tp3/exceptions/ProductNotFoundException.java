package br.edu.tp3.exceptions;

public class ProductNotFoundException extends Exception {
    public ProductNotFoundException() {
        super("Não foi possível encontrar esse produto.");
    }
}
