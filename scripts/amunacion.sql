

CREATE DATABASE IF NOT EXISTS amunacion CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE amunacion;

--catalogo tipo armas
CREATE TABLE IF NOT EXISTS tipo_arma (
    id_tipo     INT             NOT NULL,
    descripcion VARCHAR(20)     NOT NULL,
    CONSTRAINT pk_tipo_arma     PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_arma_descripcion UNIQUE (descripcion)
);

--cliente comprador
CREATE TABLE IF NOT EXISTS cliente (
    rut         VARCHAR(10) NOT NULL,
    nombre      VARCHAR(30) NOT NULL,
    apellido    VARCHAR(30) NOT NULL,
    telefono    CHAR(9)     NOT NULL,
    id_credencial VARCHAR(15) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9kK]$'),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

--tabla arma
CREATE TABLE IF NOT EXISTS arma (
    id               INT         NOT NULL AUTO_INCREMENT,
    id_tipo          INT         NOT NULL,
    marca            VARCHAR(20) NOT NULL,
    modelo           VARCHAR(30) NOT NULL,
    precio           INT         NOT NULL,
    calibre          INT      NULL,
    largo_canon      INT      NULL,
    mira             BOOLEAN  NULL,
    capacidad_cargador  INT         NULL,
    CONSTRAINT pk_arma PRIMARY KEY (id),
    CONSTRAINT fk_arma_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_arma (id_tipo),
    CONSTRAINT ck_arma_precio CHECK (precio BETWEEN 50000 AND 1000000),
    CONSTRAINT ck_arma_calibre CHECK (calibre IN (12, 16, 20)),
    CONSTRAINT ck_arma_largo_canon CHECK (largo_canon BETWEEN 40 AND 80),
    CONSTRAINT ck_arma_cargador CHECK (capacidad_cargador BETWEEN 1 AND 10),
    CONSTRAINT ck_arma_datos_por_tipo CHECK (
(id_tipo = 1 AND calibre IS NOT NULL AND largo_canon IS NOT NULL
 AND mira IS NULL AND capacidad_cargador IS NULL)
    OR
(id_tipo = 2 AND mira IS NOT NULL AND capacidad_cargador IS NOT NULL
 AND calibre IS NULL AND largo_canon IS NULL)
    )
);

-- estado de venta
CREATE TABLE IF NOT EXISTS estado_venta (
     id_estado   INT         NOT NULL,
     descripcion VARCHAR(20) NOT NULL,
    CONSTRAINT pk_estado_venta PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_venta_descripcion UNIQUE (descripcion)
    );


--tabla venta
CREATE TABLE IF NOT EXISTS venta (
    codigo      CHAR(6)     NOT NULL,
    rut_cliente VARCHAR(10) NOT NULL,
    id_arma     INT     NOT NULL,
    id_estado   INT     NOT NULL,
    CONSTRAINT pk_venta PRIMARY KEY (codigo),
    CONSTRAINT uq_venta_arma UNIQUE (id_arma),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT fk_venta_arma FOREIGN KEY (id_arma) REFERENCES arma (id),
    CONSTRAINT fk_venta_estado FOREIGN KEY (id_estado) REFERENCES estado_venta (id_estado),
    CONSTRAINT ck_venta_codigo CHECK (REGEXP_LIKE(codigo, '^[ER]-[0-9]{4}$', 'c'))
);

--dato de catalogos
INSERT IGNORE INTO tipo_arma (id_tipo, descripcion) VALUES (1, 'Escopeta');
INSERT IGNORE INTO tipo_arma (id_tipo, descripcion) VALUES (2, 'Rifle');

INSERT IGNORE INTO estado_venta (id_estado, descripcion) VALUES (1, 'En trámite');
INSERT IGNORE INTO estado_venta (id_estado, descripcion) VALUES (2, 'Autorizada');
INSERT IGNORE INTO estado_venta (id_estado, descripcion) VALUES (3, 'Entregada');