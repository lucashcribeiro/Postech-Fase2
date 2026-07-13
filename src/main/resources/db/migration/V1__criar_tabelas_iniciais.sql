CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE tipo_usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE usuario_tipo_usuario (
    usuario_id BIGINT NOT NULL REFERENCES usuario(id),
    tipo_usuario_id BIGINT NOT NULL REFERENCES tipo_usuario(id),
    PRIMARY KEY (usuario_id, tipo_usuario_id)
);

CREATE TABLE restaurante (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    endereco VARCHAR(300) NOT NULL,
    tipo_cozinha VARCHAR(100) NOT NULL,
    horario_funcionamento VARCHAR(200) NOT NULL,
    dono_usuario_id BIGINT NOT NULL REFERENCES usuario(id)
);

CREATE TABLE item_cardapio (
    id BIGSERIAL PRIMARY KEY,
    restaurante_id BIGINT NOT NULL REFERENCES restaurante(id),
    nome VARCHAR(150) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    preco NUMERIC(10,2) NOT NULL CHECK (preco > 0),
    apenas_consumo_local BOOLEAN NOT NULL,
    caminho_foto VARCHAR(500) NOT NULL
);
