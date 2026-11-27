package com.fapa.folha.service;

import com.fapa.folha.model.*;
import com.fapa.folha.repository.FuncionarioRepository;
import com.fapa.folha.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class FuncionarioService {
    /** RNF02: letras, números e caracteres especiais. */
    private static final Pattern SENHA = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");

    private final FuncionarioRepository funcionarioRepo;
    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder encoder;

    public List<Funcionario> listar() { return funcionarioRepo.findAllByOrderByNomeCompleto(); }

    public Funcionario buscar(Long id) {
        return funcionarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado."));
    }

    /** RF13 / RN02 / RN16 / RNF03: validações do cadastro e dos parâmetros por categoria. */
    public void validar(Funcionario f) {
        if (vazio(f.getMatricula())) throw new BusinessException("A matrícula é obrigatória.");
        f.setMatricula(f.getMatricula().trim());
        if (vazio(f.getNomeCompleto())) throw new BusinessException("O nome completo é obrigatório.");
        f.setNomeCompleto(f.getNomeCompleto().trim());
        if (f.getCargo() == null) throw new BusinessException("O cargo é obrigatório (Gerente, Caixa, Repositor ou RH).");
        if (f.getCategoria() == null) throw new BusinessException("A categoria de remuneração é obrigatória.");
        if (f.getDataAdmissao() == null) throw new BusinessException("A data de admissão é obrigatória.");
        if (f.getSalarioBase() == null) throw new BusinessException("O salário-base é obrigatório.");
        if (f.getSalarioBase().signum() < 0) throw new BusinessException("O salário-base não pode ser negativo.");
        f.setSalarioBase(f.getSalarioBase().setScale(2, RoundingMode.HALF_UP));

        switch (f.getCategoria()) {
            case COMISSIONADO -> {
                BigDecimal p = f.getPercentualComissao();
                if (p == null) throw new BusinessException("O percentual de comissão é obrigatório para a categoria comissionada.");
                if (p.signum() <= 0) throw new BusinessException("O percentual de comissão deve ser maior que zero.");
                if (p.compareTo(BigDecimal.valueOf(100)) > 0) throw new BusinessException("O percentual de comissão não pode ser maior que 100.");
                f.setValorUnitarioProducao(null);
            }
            case POR_PRODUCAO -> {
                BigDecimal v = f.getValorUnitarioProducao();
                if (v == null) throw new BusinessException("O valor unitário é obrigatório para a categoria por produção.");
                if (v.signum() <= 0) throw new BusinessException("O valor unitário deve ser maior que zero.");
                f.setValorUnitarioProducao(v.setScale(2, RoundingMode.HALF_UP));
                f.setPercentualComissao(null);
            }
            default -> {
                f.setPercentualComissao(null);
                f.setValorUnitarioProducao(null);
            }
        }
    }

    @Transactional
    public Funcionario cadastrar(Funcionario f, String nomeUsuario, String senha) {
        validar(f);
        if (funcionarioRepo.existsByMatricula(f.getMatricula()))
            throw new BusinessException("A matrícula " + f.getMatricula() + " já está sendo utilizada.");
        if (vazio(nomeUsuario)) throw new BusinessException("O nome de usuário é obrigatório.");
        if (usuarioRepo.existsByNomeUsuario(nomeUsuario.trim()))
            throw new BusinessException("O nome de usuário já está em uso.");
        if (senha == null || !SENHA.matcher(senha).matches())
            throw new BusinessException("A senha deve ter ao menos 8 caracteres, com letras, números e caracteres especiais.");

        f.setAtivo(true); // RN07
        Funcionario salvo = funcionarioRepo.save(f);

        Usuario u = new Usuario();
        u.setNomeUsuario(nomeUsuario.trim());
        u.setSenhaHash(encoder.encode(senha));
        u.setPerfil(perfilDo(salvo.getCargo()));
        u.setFuncionario(salvo);
        usuarioRepo.save(u);
        return salvo;
    }

    /** RF05: edita dados cadastrais (a matrícula e o salário-base têm operações próprias). */
    @Transactional
    public Funcionario editar(Long id, Funcionario dados) {
        Funcionario f = buscar(id);
        dados.setMatricula(f.getMatricula());
        dados.setSalarioBase(f.getSalarioBase());
        f.setNomeCompleto(dados.getNomeCompleto());
        f.setCargo(dados.getCargo());
        f.setCategoria(dados.getCategoria());
        f.setDataAdmissao(dados.getDataAdmissao());
        f.setPercentualComissao(dados.getPercentualComissao());
        f.setValorUnitarioProducao(dados.getValorUnitarioProducao());
        validar(f);
        usuarioRepo.findByFuncionarioId(id).ifPresent(u -> u.setPerfil(perfilDo(f.getCargo())));
        return f;
    }

    /** RF06: altera salário-base e parâmetros; folhas anteriores não são afetadas (RN09). */
    @Transactional
    public Funcionario alterarSalario(Long id, BigDecimal salario, BigDecimal percentual, BigDecimal valorUnitario) {
        Funcionario f = buscar(id);
        f.setSalarioBase(salario);
        if (f.getCategoria() == Categoria.COMISSIONADO) f.setPercentualComissao(percentual);
        if (f.getCategoria() == Categoria.POR_PRODUCAO) f.setValorUnitarioProducao(valorUnitario);
        validar(f);
        return f;
    }

    /** RF07: ativa/inativa sem excluir dados. */
    @Transactional
    public void alterarStatus(Long id, boolean ativo) {
        Funcionario f = buscar(id);
        if (f.isAtivo() == ativo)
            throw new BusinessException("O funcionário já está " + (ativo ? "ativo" : "inativo") + "; nenhuma alteração é necessária.");
        f.setAtivo(ativo);
        usuarioRepo.findByFuncionarioId(id).ifPresent(u -> u.setAtivo(ativo));
    }

    private Perfil perfilDo(Cargo cargo) { return cargo == Cargo.RH ? Perfil.RH : Perfil.FUNCIONARIO; }
    private boolean vazio(String s) { return s == null || s.isBlank(); }
}
