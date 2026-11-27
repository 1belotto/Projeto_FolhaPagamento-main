package com.fapa.folha.service.calculo;

import com.fapa.folha.model.Categoria;
import com.fapa.folha.model.Funcionario;
import com.fapa.folha.model.ItemFolha;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoProducao implements CalculoRemuneracao {
    public Categoria categoria() { return Categoria.POR_PRODUCAO; }

    /** RN15: remuneração = salário-base + (quantidade x valor unitário). */
    public ItemFolha calcular(Funcionario f, BigDecimal totalVendas, Integer quantidade) {
        ItemFolha item = ItemFolha.de(f);
        BigDecimal producao = f.getValorUnitarioProducao().multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_UP);
        item.setQuantidadeProduzida(quantidade);
        item.setValorUnitario(f.getValorUnitarioProducao());
        item.setValorProducao(producao);
        item.setRemuneracaoFinal(f.getSalarioBase().add(producao).setScale(2, RoundingMode.HALF_UP));
        return item;
    }
}
