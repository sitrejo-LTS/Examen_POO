
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE AVENTURERO CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;

/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE MAESTRO_GREMIO CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;

/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE TIPO CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;


/
CREATE TABLE MAESTRO_GREMIO (
    codigo          VARCHAR2(7)   NOT NULL,
    nombre          VARCHAR2(50)  NOT NULL,
    rango           VARCHAR2(20)  NOT NULL,
    anios_servicio  NUMBER(3)     NOT NULL,
    CONSTRAINT pk_maestro_gremio PRIMARY KEY (codigo),
    CONSTRAINT ck_maestro_codigo CHECK (REGEXP_LIKE(codigo, '^MST-(00[1-9]|0[1-9][0-9]|[1-9][0-9]{2})$')),
    CONSTRAINT ck_maestro_nombre CHECK (LENGTH(TRIM(nombre)) BETWEEN 3 AND 50),
    CONSTRAINT ck_maestro_rango  CHECK (rango IN ('VETERANO', 'ELITE', 'MAESTRO_SUPREMO')),
    CONSTRAINT ck_maestro_anios  CHECK (anios_servicio BETWEEN 1 AND 100)
);
CREATE TABLE TIPO(
                     nombre_tipo VARCHAR2(20) NOT NULL PRIMARY KEY,
                     id_tipo NUMBER(2) NOT NULL
);
CREATE TABLE AVENTURERO (
    codigo             VARCHAR2(12)  NOT NULL,
    nombre             VARCHAR2(50)  NOT NULL,
    tier               VARCHAR2(2)   NOT NULL,
    anios_experiencia  NUMBER(2)     NOT NULL,
    nivel              NUMBER(3)     NOT NULL,
    estado             VARCHAR2(15)  DEFAULT 'REGISTRADO' NOT NULL,
    nombre_tipo        VARCHAR2(20)  NOT NULL,
    cod_maestro        VARCHAR2(7)   NOT NULL,
    calidad_armadura  VARCHAR2(15),
    especializacion VARCHAR2(10),
    alcance_metros  NUMBER(3),
    CONSTRAINT pk_aventurero PRIMARY KEY (codigo),
    CONSTRAINT fk_aventurero_maestro FOREIGN KEY (cod_maestro) REFERENCES MAESTRO_GREMIO (codigo),
    CONSTRAINT fk_aventurero_tipo   FOREIGN KEY  (nombre_tipo) REFERENCES TIPO(nombre_tipo),
    CONSTRAINT ck_aventurero_codigo CHECK (REGEXP_LIKE(codigo, '^DMG-[A-Z]{4}-(00[1-9]|0[1-9][0-9]|[1-9][0-9]{2})$')),
    CONSTRAINT ck_aventurero_nombre CHECK (LENGTH(TRIM(nombre)) BETWEEN 3 AND 50),
    CONSTRAINT ck_aventurero_tier   CHECK (tier IN ('C', 'B', 'A', 'S', 'SS')),
    CONSTRAINT ck_aventurero_anios  CHECK (anios_experiencia BETWEEN 0 AND 50),
    CONSTRAINT ck_aventurero_nivel  CHECK (nivel BETWEEN 1 AND 100),
    CONSTRAINT ck_aventurero_estado CHECK (estado IN ('REGISTRADO', 'DISPONIBLE', 'EN_MISION', 'RETIRADO')),
    CONSTRAINT ck_aventurero_tipo   CHECK (nombre_tipo IN ('Cuerpo a Cuerpo', 'A Distancia')),
    CONSTRAINT ck_aventurero_armadura CHECK (calidad_armadura IN ('COMUN', 'RARA', 'EPICA', 'LEGENDARIA')),
    CONSTRAINT ck_aventurero_espec   CHECK (especializacion IN ('ARQUERO', 'MAGO')),
    CONSTRAINT ck_aventurero_alcance CHECK (alcance_metros BETWEEN 10 AND 200));

INSERT INTO TIPO VALUES ('Cuerpo a Cuerpo', 1);
INSERT INTO TIPO VALUES ('A Distancia', 2);

COMMIT;