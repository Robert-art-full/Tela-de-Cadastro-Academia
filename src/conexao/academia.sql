-- ============================================
-- BANCO DE DADOS - SISTEMA DE GESTÃO ACADEMIA
-- ============================================
CREATE DATABASE IF NOT EXISTS academia;
USE academia;
describe aluno;

-- Tabela de Planos de Assinatura
CREATE TABLE IF NOT EXISTS plano (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    valor DECIMAL(10,2) NOT NULL,
    duracao_meses INT NOT NULL
);

-- Tabela de Instrutores
CREATE TABLE IF NOT EXISTS instrutor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    telefone VARCHAR(20),
    email VARCHAR(100),
    especialidade VARCHAR(100)
);

-- Tabela de Alunos
CREATE TABLE IF NOT EXISTS aluno (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    data_nascimento DATE,
    telefone VARCHAR(20),
    email VARCHAR(100),
    peso DECIMAL(6,2),      -- até 9999.99 kg
    altura DECIMAL(5,2),    -- até 999.99 m (ex: 1.75 ou 175)
    objetivo VARCHAR(200),
    id_plano INT,
    data_matricula DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (id_plano) REFERENCES plano(id)
);

-- Tabela de Treinos
CREATE TABLE IF NOT EXISTS treino (
    id INT AUTO_INCREMENT PRIMARY KEY,
    descricao VARCHAR(200) NOT NULL,
    frequencia_semanal INT NOT NULL,
    duracao_minutos INT NOT NULL,
    id_aluno INT NOT NULL,
    id_instrutor INT NOT NULL,
    data_criacao DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (id_aluno) REFERENCES aluno(id),
    FOREIGN KEY (id_instrutor) REFERENCES instrutor(id)
);

-- Tabela de Exercícios do Treino
CREATE TABLE IF NOT EXISTS exercicio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    series INT,
    repeticoes INT,
    carga DECIMAL(5,2),
    observacao TEXT,
    id_treino INT NOT NULL,
    FOREIGN KEY (id_treino) REFERENCES treino(id)
);

-- Tabela de Avaliações Físicas
CREATE TABLE IF NOT EXISTS avaliacao_fisica (
    id INT AUTO_INCREMENT PRIMARY KEY,
    data_avaliacao DATE NOT NULL,
    peso DECIMAL(6,2),          -- até 9999.99 kg
    altura DECIMAL(5,2),        -- até 999.99
    imc DECIMAL(5,2),           -- até 999.99
    percentual_gordura DECIMAL(5,2),
    observacoes TEXT,
    id_aluno INT NOT NULL,
    id_instrutor INT NOT NULL,
    FOREIGN KEY (id_aluno) REFERENCES aluno(id),
    FOREIGN KEY (id_instrutor) REFERENCES instrutor(id)
);

-- Tabela de Modalidades (aulas coletivas)
CREATE TABLE IF NOT EXISTS modalidade (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT
);

-- Tabela de Turmas (aulas coletivas)
CREATE TABLE IF NOT EXISTS turma (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dia_semana VARCHAR(20) NOT NULL,
    horario TIME NOT NULL,
    capacidade INT NOT NULL,
    id_modalidade INT NOT NULL,
    id_instrutor INT NOT NULL,
    FOREIGN KEY (id_modalidade) REFERENCES modalidade(id),
    FOREIGN KEY (id_instrutor) REFERENCES instrutor(id)
);

-- Tabela de Matrícula em Turmas
CREATE TABLE IF NOT EXISTS matricula_turma (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_aluno INT NOT NULL,
    id_turma INT NOT NULL,
    data_matricula DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (id_aluno) REFERENCES aluno(id),
    FOREIGN KEY (id_turma) REFERENCES turma(id)
);

-- ============================================
-- DADOS DE EXEMPLO
-- ============================================
INSERT INTO plano (nome, descricao, valor, duracao_meses) VALUES
('Basic', 'Acesso à musculação', 89.90, 1),
('Premium', 'Acesso a todas as modalidades', 149.90, 1),
('Anual', 'Acesso completo + avaliações mensais', 999.90, 12);

INSERT INTO instrutor (nome, cpf, telefone, email, especialidade) VALUES
('Carlos Oliveira', '111.222.333-44', '(11) 99999-0001', 'carlos@academia.com', 'Musculação'),
('Ana Lima', '222.333.444-55', '(11) 99999-0002', 'ana@academia.com', 'Yoga e Pilates'),
('Roberto Santos', '333.444.555-66', '(11) 99999-0003', 'roberto@academia.com', 'Funcional');

INSERT INTO modalidade (nome, descricao) VALUES
('Yoga', 'Aula de yoga para todos os níveis'),
('Pilates', 'Pilates solo e com equipamentos'),
('Funcional', 'Treino funcional em grupo');