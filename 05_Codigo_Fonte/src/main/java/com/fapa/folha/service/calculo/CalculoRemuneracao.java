package com.fapa.folha.service.calculo;

import com.fapa.folha.model.Categoria;
import com.fapa.folha.model.Funcionario;
import com.fapa.folha.model.ItemFolha;

import java.math.BigDecimal;

/** Padrão Strategy (RNF08): uma nova categoria = uma nova implementação, sem alterar as existentes. */
public interface CalculoRemuneracao {
    Categoria categoria();
    ItemFolha calcular(Funcionario funcionario, BigDecimal totalVendas, Integer quantidadeProduzida);
}
