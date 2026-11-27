package com.fapa.folha.repository;

import com.fapa.folha.model.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    boolean existsByMatricula(String matricula);
    List<Funcionario> findAllByOrderByNomeCompleto();
    List<Funcionario> findByAtivoTrueOrderByNomeCompleto();
}
