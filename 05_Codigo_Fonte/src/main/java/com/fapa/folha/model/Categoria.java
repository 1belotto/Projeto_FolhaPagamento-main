package com.fapa.folha.model;

public enum Categoria {
    PADRAO("Padrão"), COMISSIONADO("Comissionado"), POR_PRODUCAO("Por produção");

    private final String label;
    Categoria(String label) { this.label = label; }
    public String getLabel() { return label; }
}
