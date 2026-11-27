package com.fapa.folha.controller;

import com.fapa.folha.model.FolhaPagamento;
import com.fapa.folha.service.BusinessException;
import com.fapa.folha.service.FolhaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/rh/folhas")
@RequiredArgsConstructor
public class FolhaController {
    private final FolhaService service;

    @GetMapping
    public String lista(Model m) {
        m.addAttribute("folhas", service.listar());
        return "folhas/lista";
    }

    @GetMapping("/gerar")
    public String gerarForm(Model m) {
        LocalDate hoje = LocalDate.now();
        return gerarView(m, hoje.getMonthValue(), hoje.getYear(), Map.of());
    }

    @PostMapping("/gerar")
    public String gerar(@RequestParam Integer mes, @RequestParam Integer ano,
                        @RequestParam Map<String, String> params, Model m) {
        try {
            Map<Long, BigDecimal> vendas = new HashMap<>();
            Map<Long, Integer> qtds = new HashMap<>();
            for (var e : params.entrySet()) {
                if (e.getValue() == null || e.getValue().isBlank()) continue;
                try {
                    if (e.getKey().startsWith("vendas_"))
                        vendas.put(Long.valueOf(e.getKey().substring(7)), new BigDecimal(e.getValue().trim().replace(',', '.')));
                    else if (e.getKey().startsWith("qtd_"))
                        qtds.put(Long.valueOf(e.getKey().substring(4)), Integer.valueOf(e.getValue().trim()));
                } catch (NumberFormatException ex) {
                    throw new BusinessException("Valor numérico inválido informado nos dados do período.");
                }
            }
            FolhaPagamento folha = service.gerar(mes, ano, vendas, qtds);
            return "redirect:/rh/folhas/" + folha.getId() + "?gerada";
        } catch (BusinessException e) {
            m.addAttribute("erro", e.getMessage());
            return gerarView(m, mes, ano, params);
        }
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, @RequestParam(required = false) String gerada, Model m) {
        m.addAttribute("folha", service.buscar(id));
        if (gerada != null) m.addAttribute("sucesso", "Folha gerada com sucesso.");
        return "folhas/ver";
    }

    private String gerarView(Model m, Integer mes, Integer ano, Map<String, String> valores) {
        m.addAttribute("mes", mes);
        m.addAttribute("ano", ano);
        m.addAttribute("ativos", service.ativos());
        m.addAttribute("valores", valores);
        return "folhas/gerar";
    }
}
