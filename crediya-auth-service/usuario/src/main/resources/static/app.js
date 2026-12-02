(() => {
    "use strict";

    // ---------------------------------------------------------------------
    // Configuración de endpoints
    // ---------------------------------------------------------------------
    const servidoPorHttp = window.location.protocol === "http:" || window.location.protocol === "https:";
    const AUTH_BASE = servidoPorHttp ? window.location.origin : "http://localhost:8080";
    const hostSolicitudes = window.location.hostname || "localhost";
    const SOLICITUDES_BASE = `http://${hostSolicitudes}:8081`;

    const CLAVE_SESION = "crediya.sesion";
    const ROLES_REGISTRO = ["ADMINISTRADOR", "ASESOR"];
    const ROL_CLIENTE = "SOLICITANTE";

    // ---------------------------------------------------------------------
    // Referencias del DOM
    // ---------------------------------------------------------------------
    const $ = (id) => document.getElementById(id);

    const vistaLogin = $("vistaLogin");
    const vistaSesion = $("vistaSesion");
    const vistaRegistro = $("vistaRegistro");
    const vistaSolicitud = $("vistaSolicitud");
    const consola = $("consola");

    const formLogin = $("formLogin");
    const formRegistro = $("formRegistro");
    const formSolicitud = $("formSolicitud");

    const botonLogin = $("botonLogin");
    const botonRegistro = $("botonRegistro");
    const botonSolicitud = $("botonSolicitud");

    let sesion = cargarSesion();
    let temporizadorExpiracion = null;

    // ---------------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------------
    function cargarSesion() {
        try {
            const crudo = sessionStorage.getItem(CLAVE_SESION);
            if (!crudo) {
                return null;
            }
            const datos = JSON.parse(crudo);
            if (!datos || !datos.token || !datos.rol) {
                return null;
            }
            if (datos.expiraEn && new Date(datos.expiraEn).getTime() <= Date.now()) {
                sessionStorage.removeItem(CLAVE_SESION);
                return null;
            }
            return datos;
        } catch (error) {
            sessionStorage.removeItem(CLAVE_SESION);
            return null;
        }
    }

    function guardarSesion(datos) {
        sesion = datos;
        sessionStorage.setItem(CLAVE_SESION, JSON.stringify(datos));
    }

    function limpiarSesion() {
        sesion = null;
        sessionStorage.removeItem(CLAVE_SESION);
        if (temporizadorExpiracion) {
            clearInterval(temporizadorExpiracion);
            temporizadorExpiracion = null;
        }
    }

    function tokenActual() {
        return sesion ? sesion.token : null;
    }

    function esRolDeRegistro(rol) {
        return ROLES_REGISTRO.includes(rol);
    }

    async function llamarApi(url, opciones = {}) {
        const cabeceras = {
            "Accept": "application/json",
            ...(opciones.body ? {"Content-Type": "application/json"} : {}),
            ...(opciones.cabeceras || {})
        };

        if (opciones.autenticado && tokenActual()) {
            cabeceras["Authorization"] = `Bearer ${tokenActual()}`;
        }

        let respuesta;
        try {
            respuesta = await fetch(url, {
                method: opciones.metodo || "GET",
                headers: cabeceras,
                body: opciones.body ? JSON.stringify(opciones.body) : undefined
            });
        } catch (error) {
            throw new Error("No fue posible conectar con el servidor. Verifica que ambos microservicios estén en ejecución.");
        }

        const texto = await respuesta.text();
        let cuerpo = null;
        if (texto) {
            try {
                cuerpo = JSON.parse(texto);
            } catch (error) {
                cuerpo = {message: texto};
            }
        }

        if (!respuesta.ok) {
            const error = new Error(
                (cuerpo && cuerpo.message) || `La operación falló con el código HTTP ${respuesta.status}.`
            );
            error.status = respuesta.status;
            error.detalles = cuerpo && cuerpo.detalles ? cuerpo.detalles : null;
            error.cuerpo = cuerpo;
            throw error;
        }

        return cuerpo;
    }

    function registrarMensaje(tipo, titulo, contenido) {
        const vacio = consola.querySelector(".consola-vacia");
        if (vacio) {
            vacio.remove();
        }

        const articulo = document.createElement("article");
        articulo.className = `mensaje ${tipo}`;

        const cabecera = document.createElement("div");
        cabecera.className = "mensaje-cabecera";

        const tituloEl = document.createElement("span");
        tituloEl.className = "mensaje-titulo";
        tituloEl.textContent = titulo;

        const hora = document.createElement("span");
        hora.className = "mensaje-hora";
        hora.textContent = new Date().toLocaleTimeString("es-CO");

        cabecera.append(tituloEl, hora);

        const cuerpo = document.createElement("div");
        cuerpo.className = "mensaje-cuerpo";
        cuerpo.appendChild(contenido);

        articulo.append(cabecera, cuerpo);
        consola.prepend(articulo);
    }

    function textoComoParrafo(texto) {
        const p = document.createElement("p");
        p.textContent = texto;
        return p;
    }

    function contenidoConDetalles(mensaje, detalles) {
        const fragmento = document.createDocumentFragment();
        fragmento.appendChild(textoComoParrafo(mensaje));

        if (detalles && typeof detalles === "object" && Object.keys(detalles).length > 0) {
            const lista = document.createElement("ul");
            Object.entries(detalles).forEach(([campo, detalle]) => {
                const item = document.createElement("li");
                item.textContent = `${campo}: ${detalle}`;
                lista.appendChild(item);
            });
            fragmento.appendChild(lista);
        }
        return fragmento;
    }

    function contenidoConJson(mensaje, objeto) {
        const fragmento = document.createDocumentFragment();
        fragmento.appendChild(textoComoParrafo(mensaje));

        const pre = document.createElement("pre");
        pre.textContent = JSON.stringify(objeto, null, 2);
        fragmento.appendChild(pre);
        return fragmento;
    }

    function mostrarExito(titulo, mensaje, objeto) {
        registrarMensaje("exito", titulo, contenidoConJson(mensaje, objeto));
    }

    function mostrarError(titulo, error) {
        const mensaje = error && error.message
            ? error.message
            : "Ocurrió un error inesperado.";

        if (error && error.status === 401 && sesion) {
            limpiarSesion();
            renderizarVistas();
        }

        registrarMensaje("error", `${titulo} (HTTP ${error && error.status ? error.status : "?"})`,
            contenidoConDetalles(mensaje, error ? error.detalles : null));
    }

    function bloquear(boton, bloqueado, textoOriginal) {
        boton.disabled = bloqueado;
        boton.textContent = bloqueado ? "Procesando..." : textoOriginal;
    }

    // ---------------------------------------------------------------------
    // Renderizado según la sesión
    // ---------------------------------------------------------------------
    function renderizarVistas() {
        const autenticado = Boolean(sesion);

        vistaLogin.classList.toggle("oculto", autenticado);
        vistaSesion.classList.toggle("oculto", !autenticado);
        vistaRegistro.classList.toggle("oculto", !autenticado || !esRolDeRegistro(sesion.rol));
        vistaSolicitud.classList.toggle("oculto", !autenticado || sesion.rol !== ROL_CLIENTE);

        if (!autenticado) {
            if (temporizadorExpiracion) {
                clearInterval(temporizadorExpiracion);
                temporizadorExpiracion = null;
            }
            return;
        }

        $("sesionResumen").textContent =
            `${sesion.nombres || "Usuario"} · ${esRolDeRegistro(sesion.rol) ? "puede registrar clientes" : "puede solicitar préstamos"}`;
        $("datoNombres").textContent = sesion.nombres || "—";
        $("datoCorreo").textContent = sesion.correoElectronico || "—";
        $("datoDocumento").textContent = sesion.documentoIdentidad || "—";

        const insignia = $("datoRol");
        insignia.textContent = sesion.rol;
        insignia.className = "insignia " + (sesion.rol === "ADMINISTRADOR"
            ? "admin"
            : sesion.rol === "ASESOR"
                ? "asesor"
                : "cliente");

        $("tokenVisible").value = sesion.token || "";

        if (sesion.rol === ROL_CLIENTE) {
            $("solDocumento").value = sesion.documentoIdentidad || "";
            $("solDocumento").readOnly = true;
        } else {
            $("solDocumento").readOnly = false;
        }

        iniciarContadorExpiracion();
    }

    function iniciarContadorExpiracion() {
        if (temporizadorExpiracion) {
            clearInterval(temporizadorExpiracion);
        }

        const actualizar = () => {
            const salida = $("tokenExpira");
            if (!sesion || !sesion.expiraEn) {
                salida.textContent = "Vigencia no informada";
                return;
            }

            const restante = new Date(sesion.expiraEn).getTime() - Date.now();
            if (restante <= 0) {
                salida.textContent = "Token expirado: vuelve a iniciar sesión";
                limpiarSesion();
                renderizarVistas();
                registrarMensaje("aviso", "Sesión expirada",
                    textoComoParrafo("El token JWT expiró. Inicia sesión nuevamente."));
                return;
            }

            const minutos = Math.floor(restante / 60000);
            const segundos = Math.floor((restante % 60000) / 1000);
            salida.textContent = `Expira en ${minutos}m ${String(segundos).padStart(2, "0")}s`;
        };

        actualizar();
        temporizadorExpiracion = setInterval(actualizar, 1000);
    }

    // ---------------------------------------------------------------------
    // Login
    // ---------------------------------------------------------------------
    formLogin.addEventListener("submit", async (evento) => {
        evento.preventDefault();

        const correo = $("loginCorreo").value.trim();
        const clave = $("loginClave").value;

        if (!correo || !clave) {
            registrarMensaje("aviso", "Datos incompletos",
                textoComoParrafo("Ingresa tu correo electrónico y tu clave."));
            return;
        }

        bloquear(botonLogin, true, "Entrar");
        try {
            const respuesta = await llamarApi(`${AUTH_BASE}/api/v1/login`, {
                metodo: "POST",
                body: {correoElectronico: correo, clave}
            });

            guardarSesion(respuesta);
            renderizarVistas();
            formLogin.reset();
            mostrarExito("Sesión iniciada", respuesta.mensaje || "Bienvenido a CrediYa.", {
                usuarioId: respuesta.usuarioId,
                nombres: respuesta.nombres,
                correoElectronico: respuesta.correoElectronico,
                documentoIdentidad: respuesta.documentoIdentidad,
                rol: respuesta.rol,
                expiraEn: respuesta.expiraEn
            });
        } catch (error) {
            mostrarError("No fue posible iniciar sesión", error);
        } finally {
            bloquear(botonLogin, false, "Entrar");
        }
    });

    $("verClave").addEventListener("click", () => {
        const campo = $("loginClave");
        const visible = campo.type === "text";
        campo.type = visible ? "password" : "text";
        $("verClave").textContent = visible ? "Ver" : "Ocultar";
    });

    document.querySelectorAll(".boton.demo").forEach((boton) => {
        boton.addEventListener("click", () => {
            $("loginCorreo").value = boton.dataset.correo || "";
            $("loginClave").value = boton.dataset.clave || "";
            $("loginCorreo").focus();
        });
    });

    $("botonSalir").addEventListener("click", () => {
        limpiarSesion();
        renderizarVistas();
        registrarMensaje("aviso", "Sesión cerrada",
            textoComoParrafo("El token se eliminó de este navegador."));
    });

    $("botonCopiarToken").addEventListener("click", async () => {
        if (!tokenActual()) {
            return;
        }
        try {
            await navigator.clipboard.writeText(tokenActual());
            registrarMensaje("exito", "Token copiado",
                textoComoParrafo("El token está en el portapapeles. Úsalo en Swagger como Bearer."));
        } catch (error) {
            const campo = $("tokenVisible");
            campo.select();
            registrarMensaje("aviso", "Copia manual",
                textoComoParrafo("El navegador no permitió copiar automáticamente. El token quedó seleccionado."));
        }
    });

    // ---------------------------------------------------------------------
    // Registro de clientes (ADMIN / ASESOR)
    // ---------------------------------------------------------------------
    formRegistro.addEventListener("submit", async (evento) => {
        evento.preventDefault();

        const salario = Number($("regSalario").value);
        const cuerpo = {
            nombres: $("regNombres").value.trim(),
            apellidos: $("regApellidos").value.trim(),
            fechaNacimiento: $("regFecha").value || null,
            direccion: $("regDireccion").value.trim() || null,
            telefono: $("regTelefono").value.trim() || null,
            correoElectronico: $("regCorreo").value.trim(),
            documentoIdentidad: $("regDocumento").value.trim(),
            salarioBase: Number.isFinite(salario) ? salario : null,
            clave: $("regClave").value
        };

        bloquear(botonRegistro, true, "Registrar cliente");
        try {
            const respuesta = await llamarApi(`${AUTH_BASE}/api/v1/usuarios`, {
                metodo: "POST",
                autenticado: true,
                body: cuerpo
            });

            mostrarExito("Cliente registrado", respuesta.mensaje || "Usuario registrado correctamente.", respuesta);
            formRegistro.reset();
        } catch (error) {
            mostrarError("No fue posible registrar el cliente", error);
        } finally {
            bloquear(botonRegistro, false, "Registrar cliente");
        }
    });

    // ---------------------------------------------------------------------
    // Solicitud de préstamo (SOLICITANTE)
    // ---------------------------------------------------------------------
    formSolicitud.addEventListener("submit", async (evento) => {
        evento.preventDefault();

        const monto = Number($("solMonto").value);
        const plazo = Number($("solPlazo").value);

        const cuerpo = {
            documentoIdentidad: $("solDocumento").value.trim(),
            monto: Number.isFinite(monto) ? monto : null,
            plazoMeses: Number.isFinite(plazo) ? plazo : null,
            tipoPrestamo: $("solTipo").value
        };

        bloquear(botonSolicitud, true, "Enviar solicitud");
        try {
            const respuesta = await llamarApi(`${SOLICITUDES_BASE}/api/v1/solicitud`, {
                metodo: "POST",
                autenticado: true,
                body: cuerpo
            });

            mostrarExito("Solicitud registrada", respuesta.mensaje || "Solicitud registrada correctamente.", respuesta);
            formSolicitud.reset();
            $("solDocumento").value = sesion.documentoIdentidad || "";
        } catch (error) {
            mostrarError("No fue posible registrar la solicitud", error);
        } finally {
            bloquear(botonSolicitud, false, "Enviar solicitud");
        }
    });

    $("botonLimpiar").addEventListener("click", () => {
        consola.innerHTML = '<p class="consola-vacia">Aún no hay operaciones. Inicia sesión para comenzar.</p>';
    });

    // ---------------------------------------------------------------------
    // Inicio
    // ---------------------------------------------------------------------
    renderizarVistas();
})();
