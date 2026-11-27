package com.fapa.folha.controller;

import com.fapa.folha.model.Cargo;
import com.fapa.folha.model.Categoria;
import com.fapa.folha.model.Funcionario;
import com.fapa.folha.service.BusinessException;
import com.fapa.folha.service.FuncionarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/rh/funcionarios")
@RequiredArgsConstructor
public class FuncionarioController {
    private final FuncionarioService service;

    @GetMapping
    public String lista(Model m) {
        m.addAttribute("funcionarios", service.listar());
        return "funcionarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model m) { return form(m, new Funcionario(), true); }

    @PostMapping
    public String salvar(@ModelAttribute("funcionario") Funcionario f, BindingResult br,
                         @RequestParam String usuario, @RequestParam String senha,
                         Model m, RedirectAttributes ra) {
        try {
            if (br.hasErrors()) throw new BusinessException("Dados inválidos: confira a data e os valores numéricos.");
            Funcionario salvo = service.cadastrar(f, usuario, senha);
            ra.addFlashAttribute("sucesso", "Funcionário cadastrado com sucesso.");
            return "redirect:/rh/funcionarios/" + salvo.getId();
        } catch (BusinessException e) {
            m.addAttribute("erro", e.getMessage());
            return form(m, f, true);
        }
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model m) {
        m.addAttribute("f", service.buscar(id));
        return "funcionarios/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model m) { return form(m, service.buscar(id), false); }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable Long id, @ModelAttribute("funcionario") Funcionario dados,
                            BindingResult br, Model m, RedirectAttributes ra) {
        try {
            if (br.hasErrors()) throw new BusinessException("Dados inválidos: confira a data e os valores numéricos.");
            service.editar(id, dados);
            ra.addFlashAttribute("sucesso", "Dados atualizados com sucesso.");
            return "redirect:/rh/funcionarios/" + id;
        } catch (BusinessException e) {
            dados.setId(id);
            dados.setMatricula(service.buscar(id).getMatricula());
            m.addAttribute("erro", e.getMessage());
            return form(m, dados, false);
        }
    }

    @PostMapping("/{id}/salario")
    public String salario(@PathVariable Long id, @RequestParam(required = false) BigDecimal salarioBase,
                          @RequestParam(required = false) BigDecimal percentualComissao,
                          @RequestParam(required = false) BigDecimal valorUnitarioProducao, RedirectAttributes ra) {
        try {
            service.alterarSalario(id, salarioBase, percentualComissao, valorUnitarioProducao);
            ra.addFlashAttribute("sucesso", "Salário e parâmetros atualizados com sucesso.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/rh/funcionarios/" + id;
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable Long id, @RequestParam boolean ativo, RedirectAttributes ra) {
        try {
            service.alterarStatus(id, ativo);
            ra.addFlashAttribute("sucesso", "Status atualizado com sucesso.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/rh/funcionarios/" + id;
    }

    private String form(Model m, Funcionario f, boolean novo) {
        m.addAttribute("funcionario", f);
        m.addAttribute("novo", novo);
        m.addAttribute("cargos", Cargo.values());
        m.addAttribute("categorias", Categoria.values());
        return "funcionarios/form";
    }
}
