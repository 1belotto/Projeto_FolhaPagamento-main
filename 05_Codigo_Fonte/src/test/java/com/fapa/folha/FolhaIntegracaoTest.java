package com.fapa.folha;

import com.fapa.folha.model.*;
import com.fapa.folha.repository.FolhaPagamentoRepository;
import com.fapa.folha.service.BusinessException;
import com.fapa.folha.service.FolhaService;
import com.fapa.folha.service.FuncionarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Integração com banco: CT11-CT15, CT17, CT34. Cada teste é revertido ao final (isolamento). */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FolhaIntegracaoTest {
    @Autowired FuncionarioService funcionarios;
    @Autowired FolhaService folhas;
    @Autowired FolhaPagamentoRepository folhaRepo;

    private Funcionario cad(String mat, Categoria cat, String sal, String perc, String unit) {
        Funcionario f = new Funcionario();
        f.setMatricula(mat); f.setNomeCompleto("Func " + mat); f.setCargo(Cargo.CAIXA); f.setCategoria(cat);
        f.setDataAdmissao(LocalDate.of(2026, 10, 1)); f.setSalarioBase(new BigDecimal(sal));
        if (perc != null) f.setPercentualComissao(new BigDecimal(perc));
        if (unit != null) f.setValorUnitarioProducao(new BigDecimal(unit));
        return funcionarios.cadastrar(f, "u" + mat, "Fapa@2026");
    }

    @Test void cadastroDefineStatusAtivo() {  // CT03
        assertTrue(cad("MF100", Categoria.PADRAO, "2000.00", null, null).isAtivo());
    }

    @Test void folhaIncluiSomenteAtivosECalculaTotal() {  // CT11, CT13, CT15
        cad("MF101", Categoria.PADRAO, "2000.00", null, null);
        Funcionario com = cad("MF102", Categoria.COMISSIONADO, "1850.00", "4.5", null);
        Funcionario pro = cad("MF103", Categoria.POR_PRODUCAO, "1600.00", null, "7.25");
        Funcionario inativo = cad("MF104", Categoria.PADRAO, "3000.00", null, null);
        funcionarios.alterarStatus(inativo.getId(), false);

        FolhaPagamento folha = folhas.gerar(1, 2027,
                Map.of(com.getId(), new BigDecimal("8250.00")), Map.of(pro.getId(), 37));

        assertEquals(3, folha.getItens().size());
        assertEquals(0, new BigDecimal("6089.50").compareTo(folha.getValorTotal()));
    }

    @Test void semAtivosBloqueiaGeracao() {  // CT12
        Funcionario f = cad("MF110", Categoria.PADRAO, "2000.00", null, null);
        funcionarios.alterarStatus(f.getId(), false);
        BusinessException e = assertThrows(BusinessException.class, () -> folhas.gerar(11, 2026, Map.of(), Map.of()));
        assertTrue(e.getMessage().contains("Não há funcionários ativos"));
        assertFalse(folhaRepo.existsByMesAndAno(11, 2026));
    }

    @Test void folhaDuplicadaBloqueada() {  // CT14
        cad("MF120", Categoria.PADRAO, "2000.00", null, null);
        folhas.gerar(12, 2026, Map.of(), Map.of());
        BusinessException e = assertThrows(BusinessException.class, () -> folhas.gerar(12, 2026, Map.of(), Map.of()));
        assertTrue(e.getMessage().contains("Já existe"));
        assertEquals(1, folhaRepo.count());
    }

    @Test void dadosVariaveisNegativosBloqueiam() {  // CT24, CT28
        Funcionario com = cad("MF130", Categoria.COMISSIONADO, "1850.00", "4.5", null);
        assertThrows(BusinessException.class, () -> folhas.gerar(2, 2027, Map.of(com.getId(), new BigDecimal("-500")), Map.of()));
        assertThrows(BusinessException.class, () -> folhas.gerar(2, 2027, Map.of(), Map.of()));
    }

    @Test void historicoPreservadoAposAlterarSalarioEInativar() {  // CT09, CT17, RN09, RN18
        Funcionario f = cad("MF140", Categoria.PADRAO, "2000.00", null, null);
        FolhaPagamento folha = folhas.gerar(10, 2026, Map.of(), Map.of());

        funcionarios.alterarSalario(f.getId(), new BigDecimal("2200.00"), null, null);
        funcionarios.alterarStatus(f.getId(), false);

        ItemFolha item = folhaRepo.findById(folha.getId()).orElseThrow().getItens().get(0);
        assertEquals(0, new BigDecimal("2000.00").compareTo(item.getSalarioBase()));
        assertEquals(0, new BigDecimal("2000.00").compareTo(item.getRemuneracaoFinal()));
        assertFalse(funcionarios.buscar(f.getId()).isAtivo());
    }

    @Test void matriculaUnica() {  // CT34
        cad("MF150", Categoria.PADRAO, "2000.00", null, null);
        assertThrows(BusinessException.class, () -> cad("MF150", Categoria.PADRAO, "2000.00", null, null));
    }
}
