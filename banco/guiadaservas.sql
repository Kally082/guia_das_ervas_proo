CREATE DATABASE IF NOT EXISTS guiadaservas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE guiadaservas;

CREATE TABLE IF NOT EXISTS usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha_hash CHAR(64) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS erva (
    id INT NOT NULL AUTO_INCREMENT,
    nome_popular VARCHAR(120) NOT NULL,
    nome_cientifico VARCHAR(150) NOT NULL,
    funcao TEXT NOT NULL,
    uso_tradicional TEXT NOT NULL,
    modo_preparo TEXT NOT NULL,
    modo_uso TEXT NOT NULL,
    caminho_foto VARCHAR(300) NOT NULL,
    referencia_cientifica TEXT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_erva_nome_cientifico (nome_cientifico)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sintoma (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sintoma_nome (nome)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fornecedor (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(30) NOT NULL,
    site VARCHAR(300) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fornecedor_nome (nome)
) ENGINE=InnoDB;

-- A contraindicação faz parte da erva (composição): se a erva é apagada, ela some junto.
CREATE TABLE IF NOT EXISTS contraindicacao (
    id INT NOT NULL AUTO_INCREMENT,
    erva_id INT NOT NULL,
    descricao TEXT NOT NULL,
    grupo_risco VARCHAR(200) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_contraindicacao_erva FOREIGN KEY (erva_id) REFERENCES erva (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Um sintoma que ainda está ligado a alguma erva não pode ser apagado (RESTRICT).
CREATE TABLE IF NOT EXISTS erva_sintoma (
    erva_id INT NOT NULL,
    sintoma_id INT NOT NULL,
    PRIMARY KEY (erva_id, sintoma_id),
    CONSTRAINT fk_erva_sintoma_erva FOREIGN KEY (erva_id) REFERENCES erva (id) ON DELETE CASCADE,
    CONSTRAINT fk_erva_sintoma_sintoma FOREIGN KEY (sintoma_id) REFERENCES sintoma (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Ao apagar um fornecedor, as ligações dele com as ervas somem (CASCADE).
CREATE TABLE IF NOT EXISTS erva_fornecedor (
    erva_id INT NOT NULL,
    fornecedor_id INT NOT NULL,
    PRIMARY KEY (erva_id, fornecedor_id),
    CONSTRAINT fk_erva_fornecedor_erva FOREIGN KEY (erva_id) REFERENCES erva (id) ON DELETE CASCADE,
    CONSTRAINT fk_erva_fornecedor_fornecedor FOREIGN KEY (fornecedor_id) REFERENCES fornecedor (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Banco dos testes
CREATE DATABASE IF NOT EXISTS guiadaservas_teste CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE guiadaservas_teste;

CREATE TABLE IF NOT EXISTS usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha_hash CHAR(64) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS erva (
    id INT NOT NULL AUTO_INCREMENT,
    nome_popular VARCHAR(120) NOT NULL,
    nome_cientifico VARCHAR(150) NOT NULL,
    funcao TEXT NOT NULL,
    uso_tradicional TEXT NOT NULL,
    modo_preparo TEXT NOT NULL,
    modo_uso TEXT NOT NULL,
    caminho_foto VARCHAR(300) NOT NULL,
    referencia_cientifica TEXT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_erva_nome_cientifico (nome_cientifico)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sintoma (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sintoma_nome (nome)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fornecedor (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(30) NOT NULL,
    site VARCHAR(300) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fornecedor_nome (nome)
) ENGINE=InnoDB;

-- A contraindicação faz parte da erva (composição): se a erva é apagada, ela some junto.
CREATE TABLE IF NOT EXISTS contraindicacao (
    id INT NOT NULL AUTO_INCREMENT,
    erva_id INT NOT NULL,
    descricao TEXT NOT NULL,
    grupo_risco VARCHAR(200) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_contraindicacao_erva FOREIGN KEY (erva_id) REFERENCES erva (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Um sintoma que ainda está ligado a alguma erva não pode ser apagado (RESTRICT).
CREATE TABLE IF NOT EXISTS erva_sintoma (
    erva_id INT NOT NULL,
    sintoma_id INT NOT NULL,
    PRIMARY KEY (erva_id, sintoma_id),
    CONSTRAINT fk_erva_sintoma_erva FOREIGN KEY (erva_id) REFERENCES erva (id) ON DELETE CASCADE,
    CONSTRAINT fk_erva_sintoma_sintoma FOREIGN KEY (sintoma_id) REFERENCES sintoma (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Ao apagar um fornecedor, as ligações dele com as ervas somem (CASCADE).
CREATE TABLE IF NOT EXISTS erva_fornecedor (
    erva_id INT NOT NULL,
    fornecedor_id INT NOT NULL,
    PRIMARY KEY (erva_id, fornecedor_id),
    CONSTRAINT fk_erva_fornecedor_erva FOREIGN KEY (erva_id) REFERENCES erva (id) ON DELETE CASCADE,
    CONSTRAINT fk_erva_fornecedor_fornecedor FOREIGN KEY (fornecedor_id) REFERENCES fornecedor (id) ON DELETE CASCADE
) ENGINE=InnoDB;

