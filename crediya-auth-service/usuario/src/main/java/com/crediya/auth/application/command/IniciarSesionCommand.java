package com.crediya.auth.application.command;

/**
 * Datos de entrada del caso de uso "iniciar sesion".
 *
 * <p>La clave viaja en texto plano desde el cliente hasta que se compara con
 * el hash almacenado; nunca se registra en logs ni se persiste.</p>
 */
public record IniciarSesionCommand(
        String correoElectronico,
        String clave
) {
}
