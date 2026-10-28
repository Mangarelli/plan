-- Esquema inicial de la base de datos, según el modelo entidad-relación del documento del proyecto.
-- Los estados y tipos se guardan como texto con el nombre del enumerado de Java y se restringen con CHECK.
-- Las fechas se guardan en hora de Uruguay.

CREATE TABLE departamento (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_departamento_nombre UNIQUE (nombre)
);

CREATE TABLE categoria (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE usuario (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100) NOT NULL,
    correo          VARCHAR(254) NOT NULL,
    contrasena_hash VARCHAR(100) NOT NULL,
    foto_url        VARCHAR(500),
    departamento_id BIGINT,
    rol             VARCHAR(20)  NOT NULL DEFAULT 'USUARIO',
    estado          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO',
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_departamento FOREIGN KEY (departamento_id) REFERENCES departamento (id),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('USUARIO', 'ADMINISTRADOR')),
    CONSTRAINT ck_usuario_estado CHECK (estado IN ('ACTIVO', 'SUSPENDIDO'))
);

-- Un usuario se convierte en organizador al activar su perfil (RF-48)
CREATE TABLE perfil_organizador (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id     BIGINT       NOT NULL,
    nombre_publico VARCHAR(100) NOT NULL,
    descripcion    VARCHAR(1000),
    foto_url       VARCHAR(500),
    whatsapp       VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_perfil_organizador_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_perfil_organizador_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
);

-- Un precio 0 indica un evento gratuito. Si motivo_ocultamiento tiene valor, el evento fue ocultado por moderación
-- y no vuelve a activarse al reactivar la cuenta del organizador.
CREATE TABLE evento (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    organizador_id      BIGINT        NOT NULL,
    categoria_id        BIGINT        NOT NULL,
    departamento_id     BIGINT        NOT NULL,
    titulo              VARCHAR(150)  NOT NULL,
    descripcion         TEXT,
    fecha_inicio        DATETIME      NOT NULL,
    fecha_fin           DATETIME,
    precio              DECIMAL(10,2) NOT NULL DEFAULT 0,
    direccion           VARCHAR(200),
    latitud             DECIMAL(9,6)  NOT NULL,
    longitud            DECIMAL(9,6)  NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    motivo_ocultamiento VARCHAR(500),
    visitas             INT           NOT NULL DEFAULT 0,
    contactos_whatsapp  INT           NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_evento_organizador FOREIGN KEY (organizador_id) REFERENCES perfil_organizador (id),
    CONSTRAINT fk_evento_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT fk_evento_departamento FOREIGN KEY (departamento_id) REFERENCES departamento (id),
    CONSTRAINT ck_evento_estado CHECK (estado IN ('ACTIVO', 'INACTIVO', 'OCULTO', 'FINALIZADO')),
    CONSTRAINT ck_evento_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    CONSTRAINT ck_evento_precio CHECK (precio >= 0)
);

-- Consulta principal: eventos vigentes de un departamento ordenados por fecha
CREATE INDEX ix_evento_departamento_estado_fecha ON evento (departamento_id, estado, fecha_inicio);

CREATE TABLE imagen (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    evento_id  BIGINT       NOT NULL,
    url        VARCHAR(500) NOT NULL,
    es_portada BOOLEAN      NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT fk_imagen_evento FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE CASCADE
);

CREATE TABLE enlace_externo (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    evento_id   BIGINT       NOT NULL,
    descripcion VARCHAR(100),
    url         VARCHAR(500) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_enlace_externo_evento FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE CASCADE
);

CREATE TABLE me_gusta (
    usuario_id BIGINT   NOT NULL,
    evento_id  BIGINT   NOT NULL,
    fecha      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (usuario_id, evento_id),
    CONSTRAINT fk_me_gusta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_me_gusta_evento FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE CASCADE
);

CREATE TABLE evento_agendado (
    usuario_id            BIGINT  NOT NULL,
    evento_id             BIGINT  NOT NULL,
    recordatorio_enviado  BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (usuario_id, evento_id),
    CONSTRAINT fk_evento_agendado_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_evento_agendado_evento FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE CASCADE
);

CREATE TABLE seguimiento (
    usuario_id     BIGINT   NOT NULL,
    organizador_id BIGINT   NOT NULL,
    fecha          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (usuario_id, organizador_id),
    CONSTRAINT fk_seguimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_seguimiento_organizador FOREIGN KEY (organizador_id) REFERENCES perfil_organizador (id) ON DELETE CASCADE
);

-- El reporte se conserva aunque el evento se elimine, para registrar su resolución (CU-28, A1 y E1)
CREATE TABLE reporte (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id       BIGINT       NOT NULL,
    evento_id        BIGINT,
    motivo           VARCHAR(20)  NOT NULL,
    comentario       VARCHAR(500),
    estado           VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
    fecha            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_resolucion DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT uk_reporte_usuario_evento UNIQUE (usuario_id, evento_id),
    CONSTRAINT fk_reporte_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_reporte_evento FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE SET NULL,
    CONSTRAINT ck_reporte_motivo CHECK (motivo IN ('FALSO', 'INAPROPIADO', 'SPAM', 'OTRO')),
    CONSTRAINT ck_reporte_estado CHECK (estado IN ('PENDIENTE', 'RESUELTO'))
);

-- Un precio nulo indica que la tarifa todavía no está habilitada
CREATE TABLE tarifa_destacado (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    duracion_dias INT           NOT NULL,
    precio        DECIMAL(10,2),
    PRIMARY KEY (id),
    CONSTRAINT uk_tarifa_destacado_duracion UNIQUE (duracion_dias),
    CONSTRAINT ck_tarifa_destacado_duracion CHECK (duracion_dias > 0),
    CONSTRAINT ck_tarifa_destacado_precio CHECK (precio IS NULL OR precio > 0)
);

-- Las fechas se completan cuando Mercado Pago aprueba el pago (RF-72).
-- Los destacados y sus pagos no se borran en cascada, porque sustentan el historial y los ingresos (RF-75 y RF-94).
CREATE TABLE destacado (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    evento_id    BIGINT      NOT NULL,
    tarifa_id    BIGINT      NOT NULL,
    fecha_inicio DATETIME,
    fecha_fin    DATETIME,
    estado       VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE_PAGO',
    PRIMARY KEY (id),
    CONSTRAINT fk_destacado_evento FOREIGN KEY (evento_id) REFERENCES evento (id),
    CONSTRAINT fk_destacado_tarifa FOREIGN KEY (tarifa_id) REFERENCES tarifa_destacado (id),
    CONSTRAINT ck_destacado_estado CHECK (estado IN ('PENDIENTE_PAGO', 'ACTIVO', 'VENCIDO', 'CANCELADO'))
);

CREATE INDEX ix_destacado_estado_fin ON destacado (estado, fecha_fin);

CREATE TABLE pago (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    destacado_id    BIGINT        NOT NULL,
    id_mercado_pago VARCHAR(64),
    importe         DECIMAL(10,2) NOT NULL,
    estado          VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    fecha           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_pago_id_mercado_pago UNIQUE (id_mercado_pago),
    CONSTRAINT fk_pago_destacado FOREIGN KEY (destacado_id) REFERENCES destacado (id),
    CONSTRAINT ck_pago_estado CHECK (estado IN ('PENDIENTE', 'APROBADO', 'RECHAZADO'))
);

CREATE TABLE notificacion (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT       NOT NULL,
    tipo       VARCHAR(30)  NOT NULL,
    mensaje    VARCHAR(500) NOT NULL,
    leida      BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_notificacion_tipo CHECK (tipo IN ('RECORDATORIO', 'NUEVO_EVENTO', 'EVENTO_MODIFICADO',
                                                    'EVENTO_CANCELADO', 'EVENTO_OCULTO', 'DESTACADO_POR_VENCER'))
);

CREATE INDEX ix_notificacion_usuario_leida ON notificacion (usuario_id, leida);
