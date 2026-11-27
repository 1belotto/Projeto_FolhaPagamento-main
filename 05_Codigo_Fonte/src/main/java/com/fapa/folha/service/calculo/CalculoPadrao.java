package com.fapa.folha.service.calculo;

import com.fapa.folha.model.Categoria;
import com.fapa.folha.model.Funcionario;
import com.fapa.folha.model.ItemFolha;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CalculoPadrao implements CalculoRemuneracao {
    public Categoria categoria() { return Categoria.PADRAO; }

    public ItemFolha calcular(Funcionario f, BigDecimal totalVendas, Integer quantidade) {
        ItemFolha item = ItemFolha.de(f);
        item.setRemuneracaoFinal(f.getSalarioBase().setScale(2));
        return item;
    }
}
