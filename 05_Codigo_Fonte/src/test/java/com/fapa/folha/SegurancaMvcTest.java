package com.fapa.folha;

import com.fapa.folha.model.*;
import com.fapa.folha.service.FolhaService;
import com.fapa.folha.service.FuncionarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Acesso e autorização: CT01, CT02, CT18, CT19, CT20. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SegurancaMvcTest {
    @Autowired MockMvc mvc;
    @Autowired FuncionarioService funcionarios;
    @Autowired FolhaService folhas;

    Long itemJoao, itemAna;

    private void cad(String mat, String user, Cargo cargo) {
        Funcionario f = new Funcionario();
        f.setMatricula(mat); f.setNomeCompleto("Func " + user); f.setCargo(cargo); f.setCategoria(Categoria.PADRAO);
        f.setDataAdmissao(LocalDate.of(2026, 10, 1)); f.setSalarioBase(new BigDecimal("2000.00"));
        funcionarios.cadastrar(f, user, "Fapa@2026");
    }

    @BeforeEach
    void preparar() {
        cad("MF201", "joao", Cargo.CAIXA);
        cad("MF202", "ana", Cargo.CAIXA);
        cad("MF203", "rh", Cargo.RH);
        FolhaPagamento folha = folhas.gerar(10, 2026, Map.of(), Map.of());
        for (ItemFolha i : folha.getItens()) {
            if (i.getMatriculaRegistrada().equals("MF201")) itemJoao = i.getId();
            if (i.getMatriculaRegistrada().equals("MF202")) itemAna = i.getId();
        }
    }

    @Test void loginValidoRedireciona() throws Exception {  // CT01
        mvc.perform(post("/login").param("username", "joao").param("password", "Fapa@2026").with(csrf()))
                .andExpect(redirectedUrl("/"));
    }

    @Test void senhaInvalidaNegaAcesso() throws Exception {  // CT02
        mvc.perform(post("/login").param("username", "joao").param("password", "errada").with(csrf()))
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test void semLoginRedirecionaParaLogin() throws Exception {
        mvc.perform(get("/rh/funcionarios")).andExpect(status().is3xxRedirection());
    }

    @Test void funcionarioVeSeuProprioDemonstrativo() throws Exception {  // CT18
        mvc.perform(get("/meu/demonstrativo/" + itemJoao).with(user("joao").roles("FUNCIONARIO")))
                .andExpect(status().isOk());
    }

    @Test void funcionarioNaoVeDadosDeOutro() throws Exception {  // CT19, CA14
        mvc.perform(get("/meu/demonstrativo/" + itemAna).with(user("joao").roles("FUNCIONARIO")))
                .andExpect(status().isForbidden());
    }

    @Test void funcionarioNaoAcessaAreaDoRh() throws Exception {  // CA16
        mvc.perform(get("/rh/funcionarios").with(user("joao").roles("FUNCIONARIO"))).andExpect(status().isForbidden());
        mvc.perform(get("/rh/folhas").with(user("joao").roles("FUNCIONARIO"))).andExpect(status().isForbidden());
    }

    @Test void rhAcessaFuncoesAdministrativas() throws Exception {  // CT20
        mvc.perform(get("/rh/funcionarios").with(user("rh").roles("RH"))).andExpect(status().isOk());
        mvc.perform(get("/rh/funcionarios/novo").with(user("rh").roles("RH"))).andExpect(status().isOk());
        mvc.perform(get("/rh/folhas").with(user("rh").roles("RH"))).andExpect(status().isOk());
        mvc.perform(get("/rh/folhas/gerar").with(user("rh").roles("RH"))).andExpect(status().isOk());
    }
}
