-- Migracion V2: tipos de prestamo disponibles en CrediYa.

INSERT INTO tipos_prestamo
    (codigo, nombre, tasa_interes_anual, monto_minimo, monto_maximo,
     plazo_minimo_meses, plazo_maximo_meses, activo)
VALUES
    ('LIBRE_INVERSION', 'Credito de libre inversion', 18.50, 1000000.00, 50000000.00, 6, 60, TRUE),
    ('VEHICULO', 'Credito de vehiculo', 14.20, 5000000.00, 150000000.00, 12, 84, TRUE),
    ('VIVIENDA', 'Credito de vivienda', 10.50, 20000000.00, 500000000.00, 60, 240, TRUE),
    ('EDUCATIVO', 'Credito educativo', 12.00, 500000.00, 30000000.00, 6, 72, TRUE),
    ('PERSONAL', 'Credito personal', 20.00, 500000.00, 20000000.00, 3, 48, TRUE),
    ('MICROCREDITO', 'Microcredito', 22.00, 300000.00, 10000000.00, 3, 36, TRUE);
