-- =====================================================================
-- Liga Austral E-Sports - Base de datos (MySQL 8)
-- Crea la base de datos liga_austral, sus tablas y los datos iniciales.
-- Ejecuta el script completo.
-- =====================================================================

DROP DATABASE IF EXISTS liga_austral;
CREATE DATABASE liga_austral CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE liga_austral;

-- Catálogo de tipos de competidor
CREATE TABLE tipo_competidor (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_competidor PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_competidor_descripcion UNIQUE (descripcion)
);

-- Organizaciones a las que representan los competidores.
CREATE TABLE organizacion (
    id         INT          NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(40)  NOT NULL,
    ciudad     VARCHAR(20)  NOT NULL,
    telefono   CHAR(9)      NOT NULL,
    CONSTRAINT pk_organizacion PRIMARY KEY (id),
    CONSTRAINT uq_organizacion_nombre UNIQUE (nombre),
    CONSTRAINT ck_organizacion_ciudad
        CHECK (ciudad IN ('Temuco', 'Valdivia', 'Osorno', 'Puerto Montt', 'Punta Arenas')),
    CONSTRAINT ck_organizacion_telefono CHECK (telefono REGEXP '^9[0-9]{8}$')
);

-- Competidores inscritos.
-- edad y plataforma se usan solo para jugadores;
-- integrantes y tiene_coach se usan solo para equipos.
CREATE TABLE competidor (
    id               INT          NOT NULL AUTO_INCREMENT,
    id_tipo          INT          NOT NULL,
    codigo           CHAR(8)      NOT NULL,
    nombre           VARCHAR(30)  NOT NULL,
    juego            VARCHAR(30)  NOT NULL,
    victorias        INT          NOT NULL,
    estado           VARCHAR(20)  NOT NULL,
    id_organizacion  INT          NOT NULL,
    patrocinado      BOOLEAN      NOT NULL,
    edad             INT          NULL,
    plataforma       VARCHAR(20)  NULL,
    integrantes      INT          NULL,
    tiene_coach      BOOLEAN      NULL,
    CONSTRAINT pk_competidor PRIMARY KEY (id),
    CONSTRAINT uq_competidor_codigo UNIQUE (codigo),
    CONSTRAINT uq_competidor_nombre UNIQUE (nombre),
    CONSTRAINT fk_competidor_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_competidor (id_tipo),
    CONSTRAINT fk_competidor_organizacion FOREIGN KEY (id_organizacion) REFERENCES organizacion (id),
    CONSTRAINT ck_competidor_codigo CHECK (codigo REGEXP '^(JUG|EQP)-[0-9]{4}$'),
    CONSTRAINT ck_competidor_victorias CHECK (victorias BETWEEN 0 AND 999),
    CONSTRAINT ck_competidor_estado
        CHECK (estado IN ('Inscrito', 'Confirmado', 'En competencia', 'Finalizado')),
    CONSTRAINT ck_competidor_edad CHECK (edad BETWEEN 16 AND 45),
    CONSTRAINT ck_competidor_integrantes CHECK (integrantes BETWEEN 2 AND 10)
);

-- Datos iniciales
INSERT INTO tipo_competidor (id_tipo, descripcion) VALUES (1, 'Jugador');
INSERT INTO tipo_competidor (id_tipo, descripcion) VALUES (2, 'Equipo');

-- Datos de ejemplo (ficticios): organizaciones, ids 1 a 5
INSERT INTO organizacion (nombre, ciudad, telefono) VALUES ('Lobos del Llaima', 'Temuco', '912345678');
INSERT INTO organizacion (nombre, ciudad, telefono) VALUES ('Calle-Calle Gaming', 'Valdivia', '987654321');
INSERT INTO organizacion (nombre, ciudad, telefono) VALUES ('Rahue Esports', 'Osorno', '956781234');
INSERT INTO organizacion (nombre, ciudad, telefono) VALUES ('Reloncaví Club', 'Puerto Montt', '934567812');
INSERT INTO organizacion (nombre, ciudad, telefono) VALUES ('Patagonia Austral GG', 'Punta Arenas', '978123456');

-- Datos de ejemplo (ficticios): jugadores
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, edad, plataforma)
VALUES (1, 'JUG-0001', 'Pewma', 'Street Fighter 6', 37, 'Confirmado', 1, TRUE, 22, 'PlayStation');
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, edad, plataforma)
VALUES (1, 'JUG-0002', 'Niebla Sur', 'Fortnite', 12, 'Inscrito', 2, FALSE, 17, 'PC');
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, edad, plataforma)
VALUES (1, 'JUG-0003', 'Volcán Osorno', 'EA Sports FC', 54, 'En competencia', 3, TRUE, 25, 'Xbox');
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, edad, plataforma)
VALUES (1, 'JUG-0004', 'Chilota', 'Clash Royale', 8, 'Inscrito', 4, FALSE, 19, 'Nintendo Switch');
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, edad, plataforma)
VALUES (1, 'JUG-0005', 'Viento Magallanes', 'Street Fighter 6', 63, 'Finalizado', 5, FALSE, 31, 'PC');

-- Datos de ejemplo (ficticios): equipos
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, integrantes, tiene_coach)
VALUES (2, 'EQP-0001', 'Lobos Rojos', 'Valorant', 41, 'Confirmado', 1, TRUE, 5, TRUE);
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, integrantes, tiene_coach)
VALUES (2, 'EQP-0002', 'Río Valdivia', 'League of Legends', 29, 'En competencia', 2, FALSE, 5, FALSE);
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, integrantes, tiene_coach)
VALUES (2, 'EQP-0003', 'Fiordo Esports', 'Rocket League', 15, 'Inscrito', 4, FALSE, 3, TRUE);
INSERT INTO competidor (id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion, patrocinado, integrantes, tiene_coach)
VALUES (2, 'EQP-0004', 'Pingüinos del Estrecho', 'Counter-Strike 2', 47, 'Confirmado', 5, TRUE, 5, TRUE);
