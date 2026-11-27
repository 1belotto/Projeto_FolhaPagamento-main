-- Script de referência (PostgreSQL). Em execução normal o Hibernate cria/atualiza as tabelas (ddl-auto=update).
-- CREATE DATABASE folha_fapa;

CREATE TABLE funcionarios (
    id BIGSERIAL PRIMARY KEY,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    nome_completo VARCHAR(150) NOT NULL,
    cargo VARCHAR(20) NOT NULL CHECK (cargo IN ('GERENTE','CAIXA','REPOSITOR','RH')),
    categoria VARCHAR(20) NOT NULL CHECK (categoria IN ('PADRAO','COMISSIONADO','POR_PRODUCAO')),
    data_admissao DATE NOT NULL,
    salario_base NUMERIC(12,2) NOT NULL CHECK (salario_base >= 0),
    percentual_comissao NUMERIC(7,2) CHECK (percentual_comissao IS NULL OR percentual_comissao > 0),
    valor_unitario_producao NUMERIC(12,2) CHECK (valor_unitario_producao IS NULL OR valor_unitario_producao > 0),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nome_usuario VARCHAR(50) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL CHECK (perfil IN ('RH','FUNCIONARIO')),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    funcionario_id BIGINT UNIQUE REFERENCES funcionarios(id)
);

CREATE TABLE folhas_pagamento (
    id BIGSERIAL PRIMARY KEY,
    mes INTEGER NOT NULL CHECK (mes BETWEEN 1 AND 12),
    ano INTEGER NOT NULL,
    valor_total NUMERIC(14,2) NOT NULL,
    data_geracao DATE NOT NULL,
    CONSTRAINT uk_folha_periodo UNIQUE (mes, ano)
);

CREATE TABLE itens_folha (
    id BIGSERIAL PRIMARY KEY,
    folha_id BIGINT NOT NULL REFERENCES folhas_pagamento(id),
    funcionario_id BIGINT NOT NULL REFERENCES funcionarios(id),
    matricula_registrada VARCHAR(255),
    nome_registrado VARCHAR(255),
    cargo_registrado VARCHAR(255),
    categoria_registrada VARCHAR(20),
    salario_base NUMERIC(12,2),
    total_vendas NUMERIC(14,2),
    percentual_comissao NUMERIC(7,2),
    valor_comissao NUMERIC(12,2),
    quantidade_produzida INTEGER,
    valor_unitario NUMERIC(12,2),
    valor_producao NUMERIC(12,2),
    remuneracao_final NUMERIC(12,2) NOT NULL
);
-- Os usuários iniciais (rh, joao, ana, pedro; senha Fapa@2026) são criados pela aplicação na primeira execução.
