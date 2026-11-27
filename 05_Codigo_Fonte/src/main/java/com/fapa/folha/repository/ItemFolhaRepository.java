package com.fapa.folha.repository;

import com.fapa.folha.model.ItemFolha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemFolhaRepository extends JpaRepository<ItemFolha, Long> {
    List<ItemFolha> findByFuncionarioIdOrderByFolhaAnoDescFolhaMesDesc(Long funcionarioId);
}
