-- Datos de ejemplo de ms-clinica.
-- Se ejecuta en cada arranque, despues de que Hibernate crea las tablas
-- (spring.jpa.defer-datasource-initialization=true). Cada INSERT verifica con
-- NOT EXISTS que el registro no exista, asi que es seguro re-ejecutarlo.
-- No se escriben ids a mano: las llaves foraneas se resuelven por subconsulta.

-- ===================== VETERINARIOS =====================
INSERT INTO veterinario (nombre, especialidad, telefono, correo)
SELECT 'Laura Gómez', 'Medicina general', '3104567890', 'laura.gomez@vetclinica.com'
WHERE NOT EXISTS (SELECT 1 FROM veterinario WHERE correo = 'laura.gomez@vetclinica.com');

INSERT INTO veterinario (nombre, especialidad, telefono, correo)
SELECT 'Andrés Restrepo', 'Cirugía', '3127894561', 'andres.restrepo@vetclinica.com'
WHERE NOT EXISTS (SELECT 1 FROM veterinario WHERE correo = 'andres.restrepo@vetclinica.com');

INSERT INTO veterinario (nombre, especialidad, telefono, correo)
SELECT 'Paula Martínez', 'Dermatología', '3159871234', 'paula.martinez@vetclinica.com'
WHERE NOT EXISTS (SELECT 1 FROM veterinario WHERE correo = 'paula.martinez@vetclinica.com');

INSERT INTO veterinario (nombre, especialidad, telefono, correo)
SELECT 'Camilo Ospina', 'Animales exóticos', '3001237788', 'camilo.ospina@vetclinica.com'
WHERE NOT EXISTS (SELECT 1 FROM veterinario WHERE correo = 'camilo.ospina@vetclinica.com');

-- ===================== MASCOTAS =====================
INSERT INTO mascota (nombre, especie, raza, fecha_nacimiento, nombre_propietario, telefono_propietario)
SELECT 'Max', 'Perro', 'Labrador', DATE '2020-03-14', 'Carlos Ruiz', '3201112233'
WHERE NOT EXISTS (SELECT 1 FROM mascota WHERE nombre = 'Max' AND nombre_propietario = 'Carlos Ruiz');

INSERT INTO mascota (nombre, especie, raza, fecha_nacimiento, nombre_propietario, telefono_propietario)
SELECT 'Luna', 'Gato', 'Siamés', DATE '2021-07-02', 'María Fernanda López', '3114445566'
WHERE NOT EXISTS (SELECT 1 FROM mascota WHERE nombre = 'Luna' AND nombre_propietario = 'María Fernanda López');

INSERT INTO mascota (nombre, especie, raza, fecha_nacimiento, nombre_propietario, telefono_propietario)
SELECT 'Rocky', 'Perro', 'Bulldog francés', DATE '2019-11-20', 'Jorge Castaño', '3017778899'
WHERE NOT EXISTS (SELECT 1 FROM mascota WHERE nombre = 'Rocky' AND nombre_propietario = 'Jorge Castaño');

INSERT INTO mascota (nombre, especie, raza, fecha_nacimiento, nombre_propietario, telefono_propietario)
SELECT 'Kiwi', 'Ave', 'Periquito australiano', DATE '2023-02-10', 'Valentina Herrera', '3186665544'
WHERE NOT EXISTS (SELECT 1 FROM mascota WHERE nombre = 'Kiwi' AND nombre_propietario = 'Valentina Herrera');

-- ===================== CITAS =====================
-- Mantiene las citas de ejemplo programadas en fechas futuras.
UPDATE cita
SET fecha_hora = (CURRENT_DATE + 1) + TIME '09:00:00'
WHERE estado = 'PROGRAMADA'
  AND motivo = 'Vacunación anual'
  AND mascota_id = (SELECT id FROM mascota WHERE nombre = 'Max' AND nombre_propietario = 'Carlos Ruiz')
  AND veterinario_id = (SELECT id FROM veterinario WHERE correo = 'laura.gomez@vetclinica.com');

UPDATE cita
SET fecha_hora = (CURRENT_DATE + 2) + TIME '10:30:00'
WHERE estado = 'PROGRAMADA'
  AND motivo = 'Revisión de piel por alergia'
  AND mascota_id = (SELECT id FROM mascota WHERE nombre = 'Luna' AND nombre_propietario = 'María Fernanda López')
  AND veterinario_id = (SELECT id FROM veterinario WHERE correo = 'paula.martinez@vetclinica.com');

INSERT INTO cita (fecha_hora, motivo, estado, mascota_id, veterinario_id)
SELECT (CURRENT_DATE + 1) + TIME '09:00:00', 'Vacunación anual', 'PROGRAMADA',
       (SELECT id FROM mascota WHERE nombre = 'Max' AND nombre_propietario = 'Carlos Ruiz'),
       (SELECT id FROM veterinario WHERE correo = 'laura.gomez@vetclinica.com')
WHERE NOT EXISTS (
    SELECT 1 FROM cita
    WHERE motivo = 'Vacunación anual'
      AND mascota_id = (SELECT id FROM mascota WHERE nombre = 'Max' AND nombre_propietario = 'Carlos Ruiz')
      AND veterinario_id = (SELECT id FROM veterinario WHERE correo = 'laura.gomez@vetclinica.com')
);

INSERT INTO cita (fecha_hora, motivo, estado, mascota_id, veterinario_id)
SELECT (CURRENT_DATE + 2) + TIME '10:30:00', 'Revisión de piel por alergia', 'PROGRAMADA',
       (SELECT id FROM mascota WHERE nombre = 'Luna' AND nombre_propietario = 'María Fernanda López'),
       (SELECT id FROM veterinario WHERE correo = 'paula.martinez@vetclinica.com')
WHERE NOT EXISTS (
    SELECT 1 FROM cita
    WHERE motivo = 'Revisión de piel por alergia'
      AND mascota_id = (SELECT id FROM mascota WHERE nombre = 'Luna' AND nombre_propietario = 'María Fernanda López')
      AND veterinario_id = (SELECT id FROM veterinario WHERE correo = 'paula.martinez@vetclinica.com')
);

INSERT INTO cita (fecha_hora, motivo, estado, mascota_id, veterinario_id)
SELECT TIMESTAMP '2026-11-28 15:00:00', 'Control posoperatorio', 'ATENDIDA',
       (SELECT id FROM mascota WHERE nombre = 'Rocky' AND nombre_propietario = 'Jorge Castaño'),
       (SELECT id FROM veterinario WHERE correo = 'andres.restrepo@vetclinica.com')
WHERE NOT EXISTS (SELECT 1 FROM cita WHERE fecha_hora = TIMESTAMP '2026-11-28 15:00:00' AND motivo = 'Control posoperatorio');

INSERT INTO cita (fecha_hora, motivo, estado, mascota_id, veterinario_id)
SELECT TIMESTAMP '2026-12-02 11:00:00', 'Corte de uñas y revisión general', 'CANCELADA',
       (SELECT id FROM mascota WHERE nombre = 'Kiwi' AND nombre_propietario = 'Valentina Herrera'),
       (SELECT id FROM veterinario WHERE correo = 'camilo.ospina@vetclinica.com')
WHERE NOT EXISTS (SELECT 1 FROM cita WHERE fecha_hora = TIMESTAMP '2026-12-02 11:00:00' AND motivo = 'Corte de uñas y revisión general');

-- ===================== HISTORIA CLINICA =====================
-- medicamento_id referencia los primeros registros de ms-inventario/data.sql.
-- Es una referencia logica: db_clinica y db_inventario son bases independientes,
-- por lo que no existe una FK ni una subconsulta entre ellas.
INSERT INTO historia_clinica (fecha, diagnostico, tratamiento, medicamento_id, cantidad, mascota_id)
SELECT DATE '2026-11-28', 'Recuperación favorable de cirugía de rodilla',
       'Reposo relativo por dos semanas y paseos cortos', 1, 1,
       (SELECT id FROM mascota WHERE nombre = 'Rocky' AND nombre_propietario = 'Jorge Castaño')
WHERE NOT EXISTS (SELECT 1 FROM historia_clinica WHERE fecha = DATE '2026-11-28' AND diagnostico = 'Recuperación favorable de cirugía de rodilla');

INSERT INTO historia_clinica (fecha, diagnostico, tratamiento, medicamento_id, cantidad, mascota_id)
SELECT DATE '2026-10-05', 'Dermatitis alérgica leve',
       'Cambio de alimento y baños con champú hipoalergénico', 2, 1,
       (SELECT id FROM mascota WHERE nombre = 'Luna' AND nombre_propietario = 'María Fernanda López')
WHERE NOT EXISTS (SELECT 1 FROM historia_clinica WHERE fecha = DATE '2026-10-05' AND diagnostico = 'Dermatitis alérgica leve');

INSERT INTO historia_clinica (fecha, diagnostico, tratamiento, medicamento_id, cantidad, mascota_id)
SELECT DATE '2026-09-12', 'Parásitos intestinales',
       'Desparasitación oral y control en tres semanas', 3, 1,
       (SELECT id FROM mascota WHERE nombre = 'Max' AND nombre_propietario = 'Carlos Ruiz')
WHERE NOT EXISTS (SELECT 1 FROM historia_clinica WHERE fecha = DATE '2026-09-12' AND diagnostico = 'Parásitos intestinales');
