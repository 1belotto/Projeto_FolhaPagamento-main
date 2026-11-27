package com.fapa.folha.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Formatação para as telas (RNF05 / CA11): R$ 1.234,56 e MM/AAAA. */
@Component("fmt")
public class Fmt {
    public String money(BigDecimal v) {
        if (v == null) return "—";
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(v).replace('\u00a0', ' ');
    }
    public String periodo(Integer mes, Integer ano) { return String.format("%02d/%d", mes, ano); }
}
