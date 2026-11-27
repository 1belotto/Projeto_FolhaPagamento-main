package com.fapa.folha.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Registro individual da folha. Guarda um "snapshot" dos dados usados no cálculo (RN18). */
@Entity
@Table(name = "itens_folha")
@Getter @Setter @NoArgsConstructor
public class ItemFolha {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "folha_id")
    private FolhaPagamento folha;
    @ManyToOne(optional = false) @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;
    private String matriculaRegistrada;
    private String nomeRegistrado;
    private String cargoRegistrado;
    @Enumerated(EnumType.STRING)
    private Categoria categoriaRegistrada;
    @Column(precision = 12, scale = 2) private BigDecimal salarioBase;
    @Column(precision = 14, scale = 2) private BigDecimal totalVendas;
    @Column(precision = 7, scale = 2)  private BigDecimal percentualComissao;
    @Column(precision = 12, scale = 2) private BigDecimal valorComissao;
    private Integer quantidadeProduzida;
    @Column(precision = 12, scale = 2) private BigDecimal valorUnitario;
    @Column(precision = 12, scale = 2) private BigDecimal valorProducao;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal remuneracaoFinal;

    public static ItemFolha de(Funcionario f) {
        ItemFolha i = new ItemFolha();
        i.funcionario = f;
        i.matriculaRegistrada = f.getMatricula();
        i.nomeRegistrado = f.getNomeCompleto();
        i.cargoRegistrado = f.getCargo().getLabel();
        i.categoriaRegistrada = f.getCategoria();
        i.salarioBase = f.getSalarioBase();
        return i;
    }
}
