package com.fapa.folha.repository;

import com.fapa.folha.model.FolhaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FolhaPagamentoRepository extends JpaRepository<FolhaPagamento, Long> {
    boolean existsByMesAndAno(Integer mes, Integer ano);
    List<FolhaPagamento> findAllByOrderByAnoDescMesDesc();
}
