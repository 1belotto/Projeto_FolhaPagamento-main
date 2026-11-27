package com.fapa.folha.model;

import java.math.BigDecimal;

/** Cargos fixos (RN03) com salário-base inicial sugerido (RN04). */
public enum Cargo {
    GERENTE("Gerente", "5000.00"), CAIXA("Caixa", "2000.00"),
    REPOSITOR("Repositor", "1600.00"), RH("RH", "3000.00");

    private final String label;
    private final BigDecimal salarioBaseInicial;
    Cargo(String label, String salario) { this.label = label; this.salarioBaseInicial = new BigDecimal(salario); }
    public String getLabel() { return label; }
    public BigDecimal getSalarioBaseInicial() { return salarioBaseInicial; }
}
