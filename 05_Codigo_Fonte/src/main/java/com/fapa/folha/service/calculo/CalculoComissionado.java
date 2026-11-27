package com.fapa.folha.service.calculo;

import com.fapa.folha.model.Categoria;
import com.fapa.folha.model.Funcionario;
import com.fapa.folha.model.ItemFolha;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoComissionado implements CalculoRemuneracao {
    public Categoria categoria() { return Categoria.COMISSIONADO; }

    /** RN14: remuneração = salário-base + (vendas x percentual / 100). */
    public ItemFolha calcular(Funcionario f, BigDecimal totalVendas, Integer quantidade) {
        ItemFolha item = ItemFolha.de(f);
        BigDecimal comissao = totalVendas.multiply(f.getPercentualComissao())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        item.setTotalVendas(totalVendas.setScale(2, RoundingMode.HALF_UP));
        item.setPercentualComissao(f.getPercentualComissao());
        item.setValorComissao(comissao);
        item.setRemuneracaoFinal(f.getSalarioBase().add(comissao).setScale(2, RoundingMode.HALF_UP));
        return item;
    }
}
