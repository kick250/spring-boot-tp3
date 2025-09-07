package br.edu.tp3.exceptions;

public class SupplierNotFoundException extends Exception {
    public SupplierNotFoundException() {
        super("Fornecedor não encontrado.");
    }
}
