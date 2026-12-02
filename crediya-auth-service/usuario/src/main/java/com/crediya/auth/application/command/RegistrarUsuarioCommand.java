package com.crediya.auth.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de entrada del caso de uso "registrar usuario".
 *
 * <p>Usamos un {@code record} para que sea inmutable y no dependa de la capa web.
 * El controlador convierte el JSON (CrearUsuarioRequest) en este command.
 * {@code clave} llega en texto plano SOLO hasta esta capa; el servicio la cifra
 * antes de construir el modelo de dominio.</p>
 */
public record RegistrarUsuarioCommand(
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        String correoElectronico,
        String documentoIdentidad,
        BigDecimal salarioBase,
        String clave
) {
}
