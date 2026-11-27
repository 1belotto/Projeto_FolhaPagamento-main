package com.fapa.folha.service;

import com.fapa.folha.model.*;
import com.fapa.folha.repository.FolhaPagamentoRepository;
import com.fapa.folha.repository.FuncionarioRepository;
import com.fapa.folha.service.calculo.CalculoFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FolhaService {
    private final FolhaPagamentoRepository folhaRepo;
    private final FuncionarioRepository funcionarioRepo;
    private final CalculoFactory factory;

    public List<FolhaPagamento> listar() { return folhaRepo.findAllByOrderByAnoDescMesDesc(); }

    public FolhaPagamento buscar(Long id) {
        return folhaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Folha não encontrada."));
    }

    public List<Funcionario> ativos() { return funcionarioRepo.findByAtivoTrueOrderByNomeCompleto(); }

    /**
     * RF09: gera a folha do mês/ano incluindo os ativos (RN07), sem duplicar (RN10),
     * bloqueando quando não há ativos (RN17) e registrando o snapshot do cálculo (RN18).
     */
    @Transactional
    public FolhaPagamento gerar(Integer mes, Integer ano, Map<Long, BigDecimal> vendas, Map<Long, Integer> quantidades) {
        if (mes == null || mes < 1 || mes > 12) throw new BusinessException("Informe um mês válido (1 a 12).");
        if (ano == null || ano < 2000 || ano > 2100) throw new BusinessException("Informe um ano válido.");
        if (folhaRepo.existsByMesAndAno(mes, ano))
            throw new BusinessException("Já existe uma folha de pagamento para " + String.format("%02d/%d", mes, ano) + ".");
        List<Funcionario> ativos = ativos();
        if (ativos.isEmpty()) throw new BusinessException("Não há funcionários ativos para inclusão na folha.");

        FolhaPagamento folha = new FolhaPagamento();
        folha.setMes(mes);
        folha.setAno(ano);
        folha.setDataGeracao(LocalDate.now());

        for (Funcionario f : ativos) {
            BigDecimal v = vendas.get(f.getId());
            Integer q = quantidades.get(f.getId());
            if (f.getCategoria() == Categoria.COMISSIONADO) {
                if (v == null) throw new BusinessException("Informe o total de vendas de " + f.getNomeCompleto() + ".");
                if (v.signum() < 0) throw new BusinessException("O total de vendas não pode ser negativo (" + f.getNomeCompleto() + ").");
            }
            if (f.getCategoria() == Categoria.POR_PRODUCAO) {
                if (q == null) throw new BusinessException("Informe a quantidade produzida de " + f.getNomeCompleto() + ".");
                if (q < 0) throw new BusinessException("A quantidade produzida não pode ser negativa (" + f.getNomeCompleto() + ").");
            }
            folha.adicionarItem(factory.obter(f.getCategoria()).calcular(f, v, q));
        }
        folha.setValorTotal(folha.calcularTotal());
        return folhaRepo.save(folha);
    }
}
