package com.fapa.folha.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "funcionarios")
@Getter @Setter @NoArgsConstructor
public class Funcionario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String matricula;
    @Column(nullable = false, length = 150)
    private String nomeCompleto;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Cargo cargo;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Categoria categoria;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate dataAdmissao;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal salarioBase;
    @Column(precision = 7, scale = 2)
    private BigDecimal percentualComissao;
    @Column(precision = 12, scale = 2)
    private BigDecimal valorUnitarioProducao;
    @Column(nullable = false)
    private boolean ativo = true;
}
