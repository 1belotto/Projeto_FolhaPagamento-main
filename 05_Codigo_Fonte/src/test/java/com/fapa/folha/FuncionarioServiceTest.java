package com.fapa.folha;

import com.fapa.folha.model.*;
import com.fapa.folha.repository.FuncionarioRepository;
import com.fapa.folha.repository.UsuarioRepository;
import com.fapa.folha.service.BusinessException;
import com.fapa.folha.service.FuncionarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/** Testes unitários de validação: CT04, CT05, CT24-CT26, CT30, CT31, CT34-CT36. */
@ExtendWith(MockitoExtension.class)
class FuncionarioServiceTest {
    @Mock FuncionarioRepository funcionarioRepo;
    @Mock UsuarioRepository usuarioRepo;
    @Mock PasswordEncoder encoder;
    @InjectMocks FuncionarioService service;

    private Funcionario base(Categoria cat) {
        Funcionario f = new Funcionario();
        f.setMatricula("MF007"); f.setNomeCompleto("João da Silva"); f.setCargo(Cargo.CAIXA);
        f.setCategoria(cat); f.setDataAdmissao(LocalDate.of(2026, 10, 1)); f.setSalarioBase(new BigDecimal("2000.00"));
        return f;
    }

    private String erro(Funcionario f) { return assertThrows(BusinessException.class, () -> service.validar(f)).getMessage(); }

    @Test void cadastroValidoPassa() { assertDoesNotThrow(() -> service.validar(base(Categoria.PADRAO))); }

    @Test void nomeVazioBloqueia() {  // CT04
        Funcionario f = base(Categoria.PADRAO); f.setNomeCompleto(" ");
        assertTrue(erro(f).contains("nome completo"));
    }

    @Test void salarioNegativoBloqueia() {  // CT05
        Funcionario f = base(Categoria.PADRAO); f.setSalarioBase(new BigDecimal("-500"));
        assertTrue(erro(f).contains("não pode ser negativo"));
    }

    @Test void comissaoObrigatoriaParaComissionado() {  // CT35
        assertTrue(erro(base(Categoria.COMISSIONADO)).contains("percentual de comissão é obrigatório"));
    }

    @Test void comissaoNegativaOuZeroBloqueia() {  // CT25, CT26
        for (String p : new String[]{"-4.5", "0"}) {
            Funcionario f = base(Categoria.COMISSIONADO); f.setPercentualComissao(new BigDecimal(p));
            assertTrue(erro(f).contains("maior que zero"));
        }
    }

    @Test void valorUnitarioObrigatorioNegativoOuZero() {  // CT36, CT30, CT31
        assertTrue(erro(base(Categoria.POR_PRODUCAO)).contains("valor unitário é obrigatório"));
        for (String v : new String[]{"-7.25", "0"}) {
            Funcionario f = base(Categoria.POR_PRODUCAO); f.setValorUnitarioProducao(new BigDecimal(v));
            assertTrue(erro(f).contains("maior que zero"));
        }
    }

    @Test void matriculaDuplicadaBloqueia() {  // CT34
        when(funcionarioRepo.existsByMatricula("MF007")).thenReturn(true);
        BusinessException e = assertThrows(BusinessException.class,
                () -> service.cadastrar(base(Categoria.PADRAO), "joao", "Fapa@2026"));
        assertTrue(e.getMessage().contains("já está sendo utilizada"));
    }

    @Test void senhaFracaBloqueia() {  // RNF02
        when(funcionarioRepo.existsByMatricula("MF007")).thenReturn(false);
        when(usuarioRepo.existsByNomeUsuario("joao")).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.cadastrar(base(Categoria.PADRAO), "joao", "12345678"));
    }
}
