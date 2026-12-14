-- En cada arranque se ejecutan estos INSERT; NOT EXISTS evita duplicados.
-- En una base nueva, el orden inicial define los ids referenciados por ms-clinica.

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Carprofeno 75 mg', 'Antiinflamatorio y analgésico veterinario para manejo posoperatorio en perros',
       'Caja x 20 tabletas', 120, 2500.00, DATE '2027-12-31'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Carprofeno 75 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Oclacitinib 5.4 mg', 'Antipruriginoso veterinario para el control de dermatitis alérgica en perros',
       'Caja x 20 tabletas', 60, 7800.00, DATE '2027-06-30'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Oclacitinib 5.4 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Fenbendazol 500 mg', 'Antiparasitario oral veterinario de amplio espectro',
       'Caja x 10 tabletas', 100, 3500.00, DATE '2028-03-31'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Fenbendazol 500 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Amoxicilina con ácido clavulánico 250/62.5 mg',
       'Antibiótico veterinario para infecciones bacterianas susceptibles',
       'Caja x 14 tabletas', 80, 3200.00, DATE '2027-11-30'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Amoxicilina con ácido clavulánico 250/62.5 mg');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Gentamicina, clotrimazol y betametasona ótica',
       'Solución veterinaria para tratamiento tópico de otitis bajo indicación profesional',
       'Frasco x 15 mL', 30, 26500.00, DATE '2027-09-30'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Gentamicina, clotrimazol y betametasona ótica');

INSERT INTO medicamento (nombre, descripcion, presentacion, stock, precio, fecha_vencimiento)
SELECT 'Vacuna antirrábica inactivada',
       'Vacuna veterinaria inactivada para inmunización contra la rabia',
       'Frasco x 1 dosis de 1 mL', 40, 12000.00, DATE '2027-05-31'
WHERE NOT EXISTS (SELECT 1 FROM medicamento WHERE nombre = 'Vacuna antirrábica inactivada');
