-- =====================================================================
-- Academia Impulso Pyme - Base de datos (MySQL 8)
-- Crea la base de datos impulso_pyme, sus tablas y datos iniciales.
-- Patrón de tabla única para inscripciones + entidad relacionada participante.
-- =====================================================================

DROP DATABASE IF EXISTS impulso_pyme;
CREATE DATABASE impulso_pyme CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE impulso_pyme;

-- Catálogo de tipos de inscripción
CREATE TABLE tipo_inscripcion (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_inscripcion PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_inscripcion_descripcion UNIQUE (descripcion)
);

-- Participantes (relación 1 a muchos con inscripción)
CREATE TABLE participante (
    id               INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(12)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    correo           VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_participante PRIMARY KEY (id),
    CONSTRAINT uq_participante_rut UNIQUE (rut)
);

-- Inscripciones registradas (tabla única).
-- cantidad_modulos y modalidad se usan solo para inscripciones de tipo Curso;
-- nivel e incluye_materiales se usan solo para inscripciones de tipo Taller.
CREATE TABLE inscripcion (
    id                  INT          NOT NULL AUTO_INCREMENT,
    codigo              VARCHAR(8)   NOT NULL,
    id_tipo             INT          NOT NULL,
    id_participante     INT          NOT NULL,
    nombre_actividad    VARCHAR(80)  NOT NULL,
    horas_totales       INT          NOT NULL,
    estado              VARCHAR(20)  NOT NULL,
    cantidad_modulos    INT          NULL,
    modalidad           VARCHAR(20)  NULL,
    nivel               VARCHAR(20)  NULL,
    incluye_materiales  BOOLEAN      NULL,
    CONSTRAINT pk_inscripcion PRIMARY KEY (id),
    CONSTRAINT uq_inscripcion_codigo UNIQUE (codigo),
    CONSTRAINT fk_inscripcion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_inscripcion (id_tipo),
    CONSTRAINT fk_inscripcion_participante FOREIGN KEY (id_participante) REFERENCES participante (id),
    CONSTRAINT ck_inscripcion_horas CHECK (horas_totales BETWEEN 2 AND 120),
    CONSTRAINT ck_inscripcion_estado CHECK (estado IN ('Pendiente', 'Confirmada', 'En curso', 'Finalizada')),
    CONSTRAINT ck_inscripcion_modulos CHECK (cantidad_modulos IS NULL OR cantidad_modulos BETWEEN 1 AND 12),
    CONSTRAINT ck_inscripcion_modalidad CHECK (modalidad IS NULL OR modalidad IN ('Presencial', 'Online', 'Hibrido')),
    CONSTRAINT ck_inscripcion_nivel CHECK (nivel IS NULL OR nivel IN ('Basico', 'Intermedio', 'Avanzado'))
);

-- Datos iniciales
INSERT INTO tipo_inscripcion (id_tipo, descripcion) VALUES (1, 'Curso');
INSERT INTO tipo_inscripcion (id_tipo, descripcion) VALUES (2, 'Taller');
