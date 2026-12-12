-- AniTrack - Base de datos (MySQL 8)
DROP DATABASE IF EXISTS anitrack;
CREATE DATABASE anitrack CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE anitrack;

CREATE TABLE usuario (
                         id              INT           NOT NULL AUTO_INCREMENT,
                         alias           VARCHAR(15)   NOT NULL,
                         contrasena      VARCHAR(15)   NOT NULL,
                         limite_minutos  DOUBLE        NOT NULL,
                         CONSTRAINT usuario_pk PRIMARY KEY (id),
                         CONSTRAINT usuario_alias_un UNIQUE (alias),
                         CONSTRAINT ck_usuario_alias_len CHECK (CHAR_LENGTH(alias) BETWEEN 4 AND 15),
                         CONSTRAINT ck_usuario_pass_len CHECK (CHAR_LENGTH(contrasena) BETWEEN 8 AND 15),
                         CONSTRAINT ck_usuario_limite CHECK (limite_minutos > 0 AND limite_minutos <= 1000)
);

CREATE TABLE tipo_obra (
                           id_tipo      INT          NOT NULL,
                           descripcion  VARCHAR(30)  NOT NULL,
                           CONSTRAINT tipo_obra_pk PRIMARY KEY (id_tipo),
                           CONSTRAINT tipo_obra_un UNIQUE (descripcion)
);

CREATE TABLE obra (
                      id                  INT           NOT NULL AUTO_INCREMENT,
                      id_usuario          INT           NOT NULL,
                      id_tipo             INT           NOT NULL,
                      codigo              CHAR(8)       NOT NULL,
                      nombre              VARCHAR(100)  NOT NULL,
                      genero              VARCHAR(30)   NOT NULL,
                      calificacion        DECIMAL(3,1)  NOT NULL,
                      estado              VARCHAR(10)   NOT NULL DEFAULT 'Por ver',
                      episodios           INT           NULL,
                      emision_finalizada  BOOLEAN       NULL,
                      duracion            INT           NULL,
                      anio                INT           NULL,
                      CONSTRAINT obra_pk PRIMARY KEY (id),
                      CONSTRAINT uq_obra_codigo_un UNIQUE (codigo),
                      CONSTRAINT obra_usuario_fk FOREIGN KEY (id_usuario) REFERENCES usuario (id),
                      CONSTRAINT obra_tipo_fk FOREIGN KEY (id_tipo) REFERENCES tipo_obra (id_tipo)
);

-- Datos ficticios
INSERT INTO tipo_obra VALUES (1, 'Anime'), (2, 'Pelicula');
INSERT INTO usuario (alias, contrasena, limite_minutos) VALUES
                                                            ('sakura_demo', 'demo12345', 1000),
                                                            ('kenji_demo',  'demo67890', 1000);