-- Eliminación de cuentas y de eventos (CU-10 y CU-23).
-- Al eliminarse la cuenta de un organizador se eliminan su perfil y sus eventos, con sus imágenes, enlaces,
-- "me gusta" y agendas (RF-11, RNF-13). Los destacados pagos se conservan sin el evento, con su tarifa, fechas,
-- estado y pago, para que los ingresos del administrador no cambien hacia atrás (RF-94). No guardan datos
-- personales: solo quedaban vinculados a la persona a través del evento.

ALTER TABLE evento DROP FOREIGN KEY fk_evento_organizador;
ALTER TABLE evento ADD CONSTRAINT fk_evento_organizador
    FOREIGN KEY (organizador_id) REFERENCES perfil_organizador (id) ON DELETE CASCADE;

ALTER TABLE destacado DROP FOREIGN KEY fk_destacado_evento;
ALTER TABLE destacado MODIFY evento_id BIGINT NULL;
ALTER TABLE destacado ADD CONSTRAINT fk_destacado_evento
    FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE SET NULL;
