package com.crediya.solicitudes.application;

import com.crediya.solicitudes.application.dto.SolicitudFiltroRequest;
import com.crediya.solicitudes.application.query.ListarSolicitudesQuery;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.FiltroSolicitudesRevision;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ListarSolicitudesQueryTest {

    @Test
    void aplicaValoresPorDefectoCuandoNoHayFiltros() {
        ListarSolicitudesQuery query = ListarSolicitudesQuery.desde(null);

        assertThat(query.estado()).isNull();
        assertThat(query.pagina()).isEqualTo(FiltroSolicitudesRevision.PAGINA_POR_DEFECTO);
        assertThat(query.tamanio()).isEqualTo(FiltroSolicitudesRevision.TAMANIO_POR_DEFECTO);
    }

    @Test
    void aceptaElNombreTecnicoDelEstado() {
        ListarSolicitudesQuery query = ListarSolicitudesQuery.desde(
                new SolicitudFiltroRequest("REVISION_MANUAL", "personal", " 1234567890 ", 1, 20));

        assertThat(query.estado()).isEqualTo(EstadoSolicitud.REVISION_MANUAL);
        assertThat(query.tipoPrestamo()).isEqualTo("personal");
        assertThat(query.documentoIdentidad()).isEqualTo("1234567890");
        assertThat(query.pagina()).isEqualTo(1);
        assertThat(query.tamanio()).isEqualTo(20);
    }

    @Test
    void aceptaLaDescripcionLegibleSinDistinguirTildesNiMayusculas() {
        ListarSolicitudesQuery query = ListarSolicitudesQuery.desde(
                new SolicitudFiltroRequest("revisión manual", null, null, null, null));

        assertThat(query.estado()).isEqualTo(EstadoSolicitud.REVISION_MANUAL);
    }

    @Test
    void rechazaUnEstadoQueNoRequiereRevision() {
        assertThatThrownBy(() -> ListarSolicitudesQuery.desde(
                new SolicitudFiltroRequest("APROBADA", null, null, 0, 10)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("Estados permitidos: PENDIENTE_DE_REVISION, RECHAZADA, REVISION_MANUAL");
    }

    @Test
    void rechazaUnEstadoInexistente() {
        assertThatThrownBy(() -> ListarSolicitudesQuery.desde(
                new SolicitudFiltroRequest("NO_EXISTE", null, null, 0, 10)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("no es valido");
    }
}
