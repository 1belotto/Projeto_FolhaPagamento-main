package com.fapa.folha.controller;

import com.fapa.folha.model.Funcionario;
import com.fapa.folha.model.ItemFolha;
import com.fapa.folha.model.Usuario;
import com.fapa.folha.repository.ItemFolhaRepository;
import com.fapa.folha.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/** Área do funcionário: só enxerga os próprios dados (RF11, RF12, RN11, CA14). */
@Controller
@RequestMapping("/meu")
@RequiredArgsConstructor
public class MeuController {
    private final UsuarioRepository usuarioRepo;
    private final ItemFolhaRepository itemRepo;

    @GetMapping
    public String salario(Authentication auth, Model m) {
        Funcionario f = atual(auth);
        m.addAttribute("f", f);
        m.addAttribute("itens", itemRepo.findByFuncionarioIdOrderByFolhaAnoDescFolhaMesDesc(f.getId()));
        return "meu/salario";
    }

    @GetMapping("/demonstrativo/{itemId}")
    public String demonstrativo(@PathVariable Long itemId, Authentication auth, Model m) {
        Funcionario f = atual(auth);
        ItemFolha item = itemRepo.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!item.getFuncionario().getId().equals(f.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado.");
        m.addAttribute("item", item);
        return "meu/demonstrativo";
    }

    private Funcionario atual(Authentication auth) {
        return usuarioRepo.findByNomeUsuario(auth.getName()).map(Usuario::getFuncionario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário sem funcionário vinculado."));
    }
}
