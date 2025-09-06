package br.edu.tp3.exceptions;

public class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException() {
        super("Funcionário não encontrado.");
    }
}
