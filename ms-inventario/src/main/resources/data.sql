-- En cada arranque se ejecutan estos INSERT; NOT EXISTS evita duplicados.
-- En una base nueva, el orden inicial define los ids referenciados por ms-clinica.

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Carprofeno 75 mg', 'Antiinflamatorio y analgesico veterinario para manejo posoperatorio en perros',
       'Caja x 20 tabletas', 120, 2500.00, DATE '2027-12-31'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Carprofeno 75 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Oclacitinib 5.4 mg', 'Antipruriginoso veterinario para el control de dermatitis alergica en perros',
       'Caja x 20 tabletas', 60, 7800.00, DATE '2027-06-30'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Oclacitinib 5.4 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Fenbendazol 500 mg', 'Antiparasitario oral veterinario de amplio espectro',
       'Caja x 10 tabletas', 100, 3500.00, DATE '2028-03-31'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Fenbendazol 500 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Amoxicilina con acido clavulanico 250/62.5 mg',
       'Antibiotico veterinario para infecciones bacterianas susceptibles',
       'Caja x 14 tabletas', 80, 3200.00, DATE '2027-11-30'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Amoxicilina con acido clavulanico 250/62.5 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Gentamicina, clotrimazol y betametasona otica',
       'Solucion veterinaria para tratamiento topico de otitis bajo indicacion profesional',
       'Frasco x 15 mL', 30, 26500.00, DATE '2027-09-30'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Gentamicina, clotrimazol y betametasona otica');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Vacuna antirrabica inactivada',
       'Vacuna veterinaria inactivada para inmunizacion contra la rabia',
       'Frasco x 1 dosis de 1 mL', 40, 12000.00, DATE '2027-05-31'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Vacuna antirrabica inactivada');
