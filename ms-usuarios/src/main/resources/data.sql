-- Datos de ejemplo de ms-usuarios.
-- Se ejecuta en cada arranque, despues de que Hibernate crea las tablas
-- (spring.jpa.defer-datasource-initialization=true). Cada INSERT verifica con
-- NOT EXISTS que el registro no exista, asi que es seguro re-ejecutarlo.
--
-- Las contraseñas ya estan cifradas con BCrypt. Credenciales de prueba:
--   admin@vetclinica.com        / Admin123*        (ADMIN)
--   recepcion@vetclinica.com    / Recepcion123*    (RECEPCIONISTA)
--   laura.gomez@vetclinica.com  / Veterinario123*  (VETERINARIO)

INSERT INTO usuario (nombre, correo, contrasena, rol, activo)
SELECT 'Administrador General', 'admin@vetclinica.com',
       '$2a$10$6VBptTSHc6Acw0tIv4z4WecCR80MHATDdkssocW00AXW56gs6X8l.', 'ADMIN', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE correo = 'admin@vetclinica.com');

INSERT INTO usuario (nombre, correo, contrasena, rol, activo)
SELECT 'Sofía Martínez', 'recepcion@vetclinica.com',
       '$2a$10$2AsDDHSvekmlkpOkNMAIb.DNGWDC18hmSjxkPP2nr3tQV.hwkdgO6', 'RECEPCIONISTA', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE correo = 'recepcion@vetclinica.com');

INSERT INTO usuario (nombre, correo, contrasena, rol, activo)
SELECT 'Laura Gómez', 'laura.gomez@vetclinica.com',
       '$2a$10$taMOHo/RPzLPimCJc/yUz.UkMnuN81pBU5H7M1ocKv8ZRyUbbMaSi', 'VETERINARIO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE correo = 'laura.gomez@vetclinica.com');
