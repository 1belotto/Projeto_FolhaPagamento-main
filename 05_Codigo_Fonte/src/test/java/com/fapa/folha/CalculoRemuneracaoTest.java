package com.fapa.folha;

import com.fapa.folha.model.*;
import com.fapa.folha.service.calculo.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Testes unitários das estratégias de cálculo: CT15, CT21, CT22, CT23, CT27, CT29, CT37. */
class CalculoRemuneracaoTest {

    private Funcionario func(Categoria cat, String sal, String perc, String unit) {
        Funcionario f = new Funcionario();
        f.setId(1L); f.setMatricula("MF900"); f.setNomeCompleto("Teste"); f.setCargo(Cargo.CAIXA);
        f.setCategoria(cat); f.setDataAdmissao(LocalDate.now()); f.setSalarioBase(new BigDecimal(sal));
        if (perc != null) f.setPercentualComissao(new BigDecimal(perc));
        if (unit != null) f.setValorUnitarioProducao(new BigDecimal(unit));
        return f;
    }

    private void assertValor(String esperado, BigDecimal obtido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtido), "esperado " + esperado + " obtido " + obtido);
    }

    @Test void padraoRecebeSomenteSalarioBase() {  // CT21
        ItemFolha i = new CalculoPadrao().calcular(func(Categoria.PADRAO, "2000.00", null, null), null, null);
        assertValor("2000.00", i.getRemuneracaoFinal());
        assertNull(i.getValorComissao());
    }

    @Test void comissionadoSomaComissao() {  // CT22
        ItemFolha i = new CalculoComissionado().calcular(func(Categoria.COMISSIONADO, "1850.00", "4.5", null), new BigDecimal("8250.00"), null);
        assertValor("371.25", i.getValorComissao());
        assertValor("2221.25", i.getRemuneracaoFinal());
    }

    @Test void producaoSomaValorProduzido() {  // CT23
        ItemFolha i = new CalculoProducao().calcular(func(Categoria.POR_PRODUCAO, "1600.00", null, "7.25"), null, 37);
        assertValor("268.25", i.getValorProducao());
        assertValor("1868.25", i.getRemuneracaoFinal());
    }

    @Test void vendasZeroNaoGeraComissao() {  // CT27
        ItemFolha i = new CalculoComissionado().calcular(func(Categoria.COMISSIONADO, "1850.00", "4.5", null), BigDecimal.ZERO, null);
        assertValor("0.00", i.getValorComissao());
        assertValor("1850.00", i.getRemuneracaoFinal());
    }

    @Test void quantidadeZeroNaoGeraProducao() {  // CT29
        ItemFolha i = new CalculoProducao().calcular(func(Categoria.POR_PRODUCAO, "1600.00", null, "7.25"), null, 0);
        assertValor("0.00", i.getValorProducao());
        assertValor("1600.00", i.getRemuneracaoFinal());
    }

    @Test void totalDaFolhaEhSomaDasRemuneracoes() {  // CT15
        CalculoFactory fac = new CalculoFactory(List.of(new CalculoPadrao(), new CalculoComissionado(), new CalculoProducao()));
        FolhaPagamento folha = new FolhaPagamento();
        folha.adicionarItem(fac.obter(Categoria.PADRAO).calcular(func(Categoria.PADRAO, "2000.00", null, null), null, null));
        folha.adicionarItem(fac.obter(Categoria.COMISSIONADO).calcular(func(Categoria.COMISSIONADO, "1850.00", "4.5", null), new BigDecimal("8250.00"), null));
        folha.adicionarItem(fac.obter(Categoria.POR_PRODUCAO).calcular(func(Categoria.POR_PRODUCAO, "1600.00", null, "7.25"), null, 37));
        assertValor("6089.50", folha.calcularTotal());
    }

    @Test void novaCategoriaEntraSemAlterarAsExistentes() {  // CT37 (estratégia extra de teste)
        CalculoRemuneracao extra = new CalculoRemuneracao() {
            public Categoria categoria() { return Categoria.PADRAO; }
            public ItemFolha calcular(Funcionario f, BigDecimal v, Integer q) {
                ItemFolha i = ItemFolha.de(f); i.setRemuneracaoFinal(BigDecimal.ONE); return i;
            }
        };
        assertDoesNotThrow(() -> new CalculoFactory(List.of(extra, new CalculoComissionado(), new CalculoProducao())));
        assertValor("2221.25", new CalculoComissionado()
                .calcular(func(Categoria.COMISSIONADO, "1850.00", "4.5", null), new BigDecimal("8250.00"), null).getRemuneracaoFinal());
    }
}
