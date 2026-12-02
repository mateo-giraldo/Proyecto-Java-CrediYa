-- Migracion V2 (HU3): columnas necesarias para autenticacion.
-- Se agregan el documento de identidad (para validar que un cliente solo cree
-- solicitudes a su propio documento) y el hash BCrypt de la clave.

ALTER TABLE usuarios ADD COLUMN documento_identidad VARCHAR(15);
ALTER TABLE usuarios ADD COLUMN clave_hash VARCHAR(100);

-- Los usuarios creados antes de la HU3 reciben un documento unico derivado de su id.
UPDATE usuarios
SET documento_identidad = CONCAT('9', LPAD(CAST(id AS VARCHAR), 9, '0'))
WHERE documento_identidad IS NULL;

-- Clave temporal para usuarios historicos: Cambiar123*
-- El administrador puede reemplazarla en una historia posterior de gestion de usuarios.
UPDATE usuarios
SET clave_hash = '$2a$12$LEK2qicKonhgP3fB3.M0SeIZx0Yd3zMIvPJhm2IQ60nuMZmeFrf2m'
WHERE clave_hash IS NULL;

ALTER TABLE usuarios ALTER COLUMN documento_identidad SET NOT NULL;
ALTER TABLE usuarios ALTER COLUMN clave_hash SET NOT NULL;

ALTER TABLE usuarios
    ADD CONSTRAINT uk_usuarios_documento_identidad UNIQUE (documento_identidad);
