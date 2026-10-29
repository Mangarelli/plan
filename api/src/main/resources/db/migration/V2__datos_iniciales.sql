-- Datos fijos que la plataforma necesita para funcionar.

INSERT INTO departamento (id, nombre) VALUES
    (1, 'Artigas'),
    (2, 'Canelones'),
    (3, 'Cerro Largo'),
    (4, 'Colonia'),
    (5, 'Durazno'),
    (6, 'Flores'),
    (7, 'Florida'),
    (8, 'Lavalleja'),
    (9, 'Maldonado'),
    (10, 'Montevideo'),
    (11, 'Paysandú'),
    (12, 'Río Negro'),
    (13, 'Rivera'),
    (14, 'Rocha'),
    (15, 'Salto'),
    (16, 'San José'),
    (17, 'Soriano'),
    (18, 'Tacuarembó'),
    (19, 'Treinta y Tres');

-- Lista inicial; el administrador puede modificarla desde la plataforma (RF-95)
INSERT INTO categoria (nombre) VALUES
    ('Música'),
    ('Teatro'),
    ('Danza'),
    ('Cine'),
    ('Carnaval'),
    ('Arte y exposiciones'),
    ('Ferias'),
    ('Gastronomía'),
    ('Deportes'),
    ('Infantiles'),
    ('Talleres y charlas'),
    ('Otros');

-- Duraciones de destacado (RF-70). Los precios se fijan antes de habilitar los destacados, tomando como referencia
-- los montos indicados por los organizadores del grupo foco.
INSERT INTO tarifa_destacado (duracion_dias, precio) VALUES
    (3, NULL),
    (7, NULL),
    (30, NULL);
