-- Migracion V3 (HU3): usuarios iniciales para poder operar el sistema.
-- Las claves se almacenan cifradas con BCrypt (fuerza 12).
--
-- Credenciales de demostracion:
--   admin@crediya.com    / Admin123*
--   asesor@crediya.com   / Asesor123*
--   cliente@crediya.com  / Cliente123*
--
-- El documento del cliente coincide con el catalogo del microservicio de
-- solicitudes para que pueda crear solicitudes en el entorno local.

INSERT INTO usuarios
    (nombres, apellidos, fecha_nacimiento, direccion, telefono, correo_electronico,
     documento_identidad, salario_base, clave_hash, rol)
SELECT 'Administrador', 'CrediYa', DATE '1985-01-15', 'Sede principal', '3000000001',
       'admin@crediya.com', '1000000001', 15000000.00,
       '$2a$12$LEK2qicKonhgP3fB3.M0SeIZx0Yd3zMIvPJhm2IQ60nuMZmeFrf2m', 'ADMINISTRADOR'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo_electronico = 'admin@crediya.com');

INSERT INTO usuarios
    (nombres, apellidos, fecha_nacimiento, direccion, telefono, correo_electronico,
     documento_identidad, salario_base, clave_hash, rol)
SELECT 'Asesor', 'CrediYa', DATE '1990-06-20', 'Sede principal', '3000000002',
       'asesor@crediya.com', '1000000002', 6000000.00,
       '$2a$12$VlnhaZisufPuC/qqNeU4QuBZhLWwbkSaGo6aeirsi03ONMUvjJhjC', 'ASESOR'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo_electronico = 'asesor@crediya.com');

INSERT INTO usuarios
    (nombres, apellidos, fecha_nacimiento, direccion, telefono, correo_electronico,
     documento_identidad, salario_base, clave_hash, rol)
SELECT 'Cliente', 'Prueba', DATE '1995-09-10', 'Calle 10 # 20-30', '3000000003',
       'cliente@crediya.com', '1234567890', 2500000.00,
       '$2a$12$V/6OPi.sMpSuevIwgSs0CuUxh03ceBUbcMW6n622M0oBx6uKTNRK.', 'SOLICITANTE'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo_electronico = 'cliente@crediya.com');
