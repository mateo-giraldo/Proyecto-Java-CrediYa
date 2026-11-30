package com.crediya.auth.domain.port.out;

/**
 * Puerto de salida para el cifrado de contrasenas.
 *
 * <p>En esta historia (registro de solicitante) aun no se pide contrasena,
 * pero el puerto queda listo para la historia de inicio de sesion.</p>
 */
public interface PasswordEncoderPort {

    String encriptar(String passwordPlano);

    boolean coincide(String passwordPlano, String passwordEncriptado);
}
