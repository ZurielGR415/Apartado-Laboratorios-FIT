-- Esquema alineado con ApartadosLabFIT.accdb (Microsoft Access / UCanAccess)

CREATE TABLE Edificios (
    Prefijo VARCHAR(10) PRIMARY KEY,
    Nombre  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE Laboratorios (
    Clave           VARCHAR(10) PRIMARY KEY,
    PrefijoEdificio VARCHAR(10) NOT NULL REFERENCES Edificios (Prefijo),
    Nombre          VARCHAR(100) NOT NULL,
    Planta          VARCHAR(50) NOT NULL,
    Capacidad       INT NOT NULL,
    Equipos         INT NOT NULL,
    Responsable     VARCHAR(100),
    Software        VARCHAR(255),
    Caracteristicas VARCHAR(255),
    Estado          VARCHAR(50) NOT NULL DEFAULT 'Disponible',
    Motivo          VARCHAR(255),
    Reapertura      VARCHAR(50)
);

CREATE TABLE Maestros (
    Id           INT PRIMARY KEY,
    Nombre       VARCHAR(100) NOT NULL UNIQUE,
    Correo       VARCHAR(100) NOT NULL UNIQUE,
    Departamento VARCHAR(100)
);

CREATE TABLE Apartados (
    Folio         VARCHAR(20) PRIMARY KEY,
    ClaveLab      VARCHAR(10) NOT NULL REFERENCES Laboratorios (Clave),
    IdMaestro     INT NOT NULL REFERENCES Maestros (Id),
    NombreMaestro VARCHAR(100) NOT NULL,
    NombreLab     VARCHAR(100) NOT NULL,
    Fecha         VARCHAR(20) NOT NULL,
    HoraInicio    INT NOT NULL,
    HoraFin       INT NOT NULL,
    Materia       VARCHAR(100) NOT NULL,
    Grupo         VARCHAR(20) NOT NULL,
    Alumnos       INT NOT NULL,
    Estado        VARCHAR(50) NOT NULL DEFAULT 'Confirmado',
    Motivo        VARCHAR(255),
    Anotacion     VARCHAR(255)
);

CREATE TABLE NotasLaboratorio (
    ClaveLab VARCHAR(50) NOT NULL REFERENCES Laboratorios (Clave),
    Texto    VARCHAR(255) NOT NULL
);

CREATE INDEX idx_apartados_lab_fecha ON Apartados (ClaveLab, Fecha);
CREATE INDEX idx_apartados_maestro_fecha ON Apartados (IdMaestro, Fecha);
