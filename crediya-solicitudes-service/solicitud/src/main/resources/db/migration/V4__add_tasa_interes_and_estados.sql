-- Migracion V4 (HU4): datos que necesita el asesor para revisar solicitudes.
-- El catalogo local de clientes mantiene una copia del salario base que el
-- microservicio de usuarios expone en el perfil del solicitante.

ALTER TABLE clientes ADD COLUMN salario_base DECIMAL(12, 2) NOT NULL DEFAULT 0;

UPDATE clientes SET salario_base = 4500000.00 WHERE documento_identidad = '1020304050';
UPDATE clientes SET salario_base = 6200000.00 WHERE documento_identidad = '1032456789';
UPDATE clientes SET salario_base = 3800000.00 WHERE documento_identidad = '1098765432';
UPDATE clientes SET salario_base = 2500000.00 WHERE documento_identidad = '1234567890';

-- Estados de negocio que requieren revision manual.
-- La columna estado es VARCHAR, por lo que no requiere cambios de estructura.

-- Solicitudes de demostracion para que el listado del asesor tenga datos
-- desde el primer arranque. Una solicitud aprobada permite ver la deuda
-- mensual calculada con amortizacion francesa.
INSERT INTO solicitudes
    (documento_identidad, monto, plazo_meses, tipo_prestamo_id, estado, fecha_solicitud)
SELECT '1020304050', 12000000.00, 36, id, 'PENDIENTE_DE_REVISION', DATEADD('DAY', -1, CURRENT_TIMESTAMP)
FROM tipos_prestamo WHERE codigo = 'LIBRE_INVERSION';

INSERT INTO solicitudes
    (documento_identidad, monto, plazo_meses, tipo_prestamo_id, estado, fecha_solicitud)
SELECT '1032456789', 40000000.00, 60, id, 'REVISION_MANUAL', DATEADD('DAY', -2, CURRENT_TIMESTAMP)
FROM tipos_prestamo WHERE codigo = 'VEHICULO';

INSERT INTO solicitudes
    (documento_identidad, monto, plazo_meses, tipo_prestamo_id, estado, fecha_solicitud)
SELECT '1098765432', 5000000.00, 24, id, 'RECHAZADA', DATEADD('DAY', -3, CURRENT_TIMESTAMP)
FROM tipos_prestamo WHERE codigo = 'PERSONAL';

INSERT INTO solicitudes
    (documento_identidad, monto, plazo_meses, tipo_prestamo_id, estado, fecha_solicitud)
SELECT '1234567890', 6000000.00, 24, id, 'PENDIENTE_DE_REVISION', DATEADD('DAY', -4, CURRENT_TIMESTAMP)
FROM tipos_prestamo WHERE codigo = 'LIBRE_INVERSION';

INSERT INTO solicitudes
    (documento_identidad, monto, plazo_meses, tipo_prestamo_id, estado, fecha_solicitud)
SELECT '1234567890', 3500000.00, 18, id, 'APROBADA', DATEADD('DAY', -10, CURRENT_TIMESTAMP)
FROM tipos_prestamo WHERE codigo = 'PERSONAL';

INSERT INTO solicitudes
    (documento_identidad, monto, plazo_meses, tipo_prestamo_id, estado, fecha_solicitud)
SELECT '1234567890', 2000000.00, 12, id, 'APROBADA', DATEADD('DAY', -20, CURRENT_TIMESTAMP)
FROM tipos_prestamo WHERE codigo = 'EDUCATIVO';
