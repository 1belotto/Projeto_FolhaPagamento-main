package com.fapa.folha.config;

import com.fapa.folha.model.*;
import com.fapa.folha.repository.UsuarioRepository;
import com.fapa.folha.service.FuncionarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Carga inicial com dados fictícios (somente quando o banco está vazio). Senha de todos: Fapa@2026 */
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final FuncionarioService service;
    private final UsuarioRepository usuarios;

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;
        criar("MF001", "Maria Souza", Cargo.RH, Categoria.PADRAO, "3000.00", null, null, "rh");
        criar("MF002", "João da Silva", Cargo.CAIXA, Categoria.PADRAO, "2000.00", null, null, "joao");
        criar("MF003", "Ana Pereira", Cargo.CAIXA, Categoria.COMISSIONADO, "1850.00", "4.50", null, "ana");
        criar("MF004", "Pedro Lima", Cargo.REPOSITOR, Categoria.POR_PRODUCAO, "1600.00", null, "7.25", "pedro");
    }

    private void criar(String mat, String nome, Cargo cargo, Categoria cat, String sal, String perc, String unit, String user) {
        Funcionario f = new Funcionario();
        f.setMatricula(mat); f.setNomeCompleto(nome); f.setCargo(cargo); f.setCategoria(cat);
        f.setDataAdmissao(LocalDate.of(2026, 10, 1)); f.setSalarioBase(new BigDecimal(sal));
        if (perc != null) f.setPercentualComissao(new BigDecimal(perc));
        if (unit != null) f.setValorUnitarioProducao(new BigDecimal(unit));
        service.cadastrar(f, user, "Fapa@2026");
    }
}
