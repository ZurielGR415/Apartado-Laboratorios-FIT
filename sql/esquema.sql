CREATE TABLE edificio (
    prefijo VARCHAR(10) PRIMARY KEY,
    nombre  VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE laboratorio (
    clave            VARCHAR(20) PRIMARY KEY,
    prefijo_edificio VARCHAR(10) NOT NULL REFERENCES edificio (prefijo) ON UPDATE CASCADE ON DELETE CASCADE,
    nombre           VARCHAR(80) NOT NULL,
    planta           VARCHAR(30) NOT NULL,
    capacidad        INT NOT NULL CHECK (capacidad > 0),
    equipos          INT NOT NULL CHECK (equipos >= 0),
    responsable      VARCHAR(80),
    software         VARCHAR(200),
    caracteristicas  VARCHAR(300),
    estado           VARCHAR(20) NOT NULL DEFAULT 'Disponible',
    motivo           VARCHAR(200),
    reapertura       DATE
);

CREATE TABLE maestro (
    id           INT PRIMARY KEY,
    nombre       VARCHAR(60) NOT NULL UNIQUE,
    correo       VARCHAR(120) NOT NULL UNIQUE,
    departamento VARCHAR(80) NOT NULL DEFAULT 'Sin asignar'
);

CREATE TABLE apartado (
    folio             VARCHAR(12) PRIMARY KEY,
    clave_laboratorio VARCHAR(20) NOT NULL REFERENCES laboratorio (clave) ON UPDATE CASCADE ON DELETE CASCADE,
    id_maestro        INT NOT NULL REFERENCES maestro (id),
    fecha             DATE NOT NULL,
    hora_inicio       INT NOT NULL CHECK (hora_inicio BETWEEN 7 AND 20),
    hora_fin          INT NOT NULL CHECK (hora_fin BETWEEN 8 AND 21),
    materia           VARCHAR(60) NOT NULL,
    grupo             VARCHAR(10) NOT NULL,
    alumnos           INT NOT NULL CHECK (alumnos > 0),
    estado            VARCHAR(20) NOT NULL DEFAULT 'Confirmado',
    motivo            VARCHAR(300),
    CHECK (hora_fin > hora_inicio)
);

CREATE TABLE nota_laboratorio (
    id                INT PRIMARY KEY,
    clave_laboratorio VARCHAR(20) NOT NULL REFERENCES laboratorio (clave) ON UPDATE CASCADE ON DELETE CASCADE,
    texto             VARCHAR(500) NOT NULL
);

CREATE TABLE anotacion_apartado (
    folio VARCHAR(12) PRIMARY KEY REFERENCES apartado (folio) ON UPDATE CASCADE ON DELETE CASCADE,
    texto VARCHAR(500) NOT NULL
);

CREATE INDEX idx_apartado_lab_fecha ON apartado (clave_laboratorio, fecha);
CREATE INDEX idx_apartado_maestro_fecha ON apartado (id_maestro, fecha);
