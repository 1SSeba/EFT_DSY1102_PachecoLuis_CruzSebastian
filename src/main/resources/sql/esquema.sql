CREATE DATABASE IF NOT EXISTS fogon_austral;
USE fogon_austral;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(254) NOT NULL,

    CONSTRAINT PK_CLIENTE PRIMARY KEY (rut)
);

CREATE TABLE IF NOT EXISTS evento (
    codigo CHAR(8) NOT NULL,
    rut VARCHAR(10) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    fecha DATE NOT NULL,
    invitados INT NOT NULL,
    lugar VARCHAR(80) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Cotizado',

    horas INT,
    torta BOOLEAN,
    tema VARCHAR(20),
    animacion BOOLEAN,
    servicio VARCHAR(20),

    CONSTRAINT PK_EVENTO PRIMARY KEY (codigo),
    CONSTRAINT FK_EVENTO_CLIENTE FOREIGN KEY (rut) REFERENCES cliente (rut)
);
