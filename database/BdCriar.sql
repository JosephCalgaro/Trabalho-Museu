
-- =============================================
-- BANCO DE DADOS: TRABALHOIMPLEMENTACAO
-- =============================================

CREATE DATABASE IF NOT EXISTS TrabalhoImplementacao
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE TrabalhoImplementacao;


-- =============================================
-- TABELA: USUARIO
-- =============================================

CREATE TABLE IF NOT EXISTS usuario (

                                       id INT NOT NULL AUTO_INCREMENT,

                                       nome VARCHAR(100) NOT NULL,

    email VARCHAR(150) NOT NULL,

    senha_hash VARCHAR(255) NOT NULL,

    perfil ENUM(
                   'ADMINISTRADOR',
                   'EDITOR',
                   'LEITOR'
               ) NOT NULL DEFAULT 'LEITOR',

    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    UNIQUE KEY uk_usuario_email (email)

    ) ENGINE = InnoDB;


-- =============================================
-- TABELA: CATEGORIA
-- =============================================

CREATE TABLE IF NOT EXISTS categoria (

                                         id INT NOT NULL AUTO_INCREMENT,

                                         nome VARCHAR(60) NOT NULL,

    PRIMARY KEY (id),

    UNIQUE KEY uk_categoria_nome (nome)

    ) ENGINE = InnoDB;


-- =============================================
-- TABELA: NOTICIA
-- =============================================

CREATE TABLE IF NOT EXISTS noticia (

                                       id INT NOT NULL AUTO_INCREMENT,

                                       titulo VARCHAR(200) NOT NULL,

    resumo VARCHAR(500),

    texto TEXT,

    imagem_capa VARCHAR(500),

    status ENUM(
                   'RASCUNHO',
                   'PUBLICADA',
                   'ARQUIVADA'
               ) NOT NULL DEFAULT 'RASCUNHO',

    destaque BOOLEAN NOT NULL DEFAULT FALSE,

    criada_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    publicada_em DATETIME NULL,

    atualizada_em DATETIME NOT NULL
    DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    categoria_id INT NOT NULL,

    usuario_id INT NOT NULL,

    PRIMARY KEY (id),

    INDEX idx_noticia_categoria (categoria_id),

    INDEX idx_noticia_usuario (usuario_id),

    INDEX idx_noticia_feed (status, destaque, publicada_em),

    CONSTRAINT fk_noticia_categoria
    FOREIGN KEY (categoria_id)
    REFERENCES categoria (id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,

    CONSTRAINT fk_noticia_usuario
    FOREIGN KEY (usuario_id)
    REFERENCES usuario (id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE

    ) ENGINE = InnoDB;
