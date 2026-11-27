package com.fapa.folha.service.calculo;

import com.fapa.folha.model.Categoria;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class CalculoFactory {
    private final Map<Categoria, CalculoRemuneracao> estrategias = new EnumMap<>(Categoria.class);

    public CalculoFactory(List<CalculoRemuneracao> lista) {
        lista.forEach(c -> estrategias.put(c.categoria(), c));
    }

    public CalculoRemuneracao obter(Categoria categoria) {
        CalculoRemuneracao c = estrategias.get(categoria);
        if (c == null) throw new IllegalStateException("Sem cálculo para a categoria " + categoria);
        return c;
    }
}
