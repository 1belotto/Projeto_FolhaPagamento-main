package com.fapa.folha.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "folhas_pagamento", uniqueConstraints = @UniqueConstraint(columnNames = {"mes", "ano"}))
@Getter @Setter @NoArgsConstructor
public class FolhaPagamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Integer mes;
    @Column(nullable = false)
    private Integer ano;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;
    @Column(nullable = false)
    private LocalDate dataGeracao;
    @OneToMany(mappedBy = "folha", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemFolha> itens = new ArrayList<>();

    public void adicionarItem(ItemFolha item) {
        item.setFolha(this);
        itens.add(item);
    }

    /** RN08: total = soma das remunerações finais. */
    public BigDecimal calcularTotal() {
        return itens.stream().map(ItemFolha::getRemuneracaoFinal)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2);
    }
}
