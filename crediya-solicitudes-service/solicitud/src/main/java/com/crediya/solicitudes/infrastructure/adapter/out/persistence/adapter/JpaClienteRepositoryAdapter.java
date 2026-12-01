package com.crediya.solicitudes.infrastructure.adapter.out.persistence.adapter;

import com.crediya.solicitudes.domain.port.out.ClienteConsultaPort;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataClienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

/**
 * Validacion de clientes contra el catalogo local. La consulta es imperativa y
 * solo verifica la existencia del documento para clientes activos.
 */
@Repository
public class JpaClienteRepositoryAdapter implements ClienteConsultaPort {

    private static final Logger log = LoggerFactory.getLogger(JpaClienteRepositoryAdapter.class);

    private final SpringDataClienteRepository springDataClienteRepository;

    public JpaClienteRepositoryAdapter(SpringDataClienteRepository springDataClienteRepository) {
        this.springDataClienteRepository = springDataClienteRepository;
    }

    @Override
    public boolean existeClienteActivo(String documentoIdentidad) {
        boolean existe = springDataClienteRepository
                .existsByDocumentoIdentidadAndActivoTrue(documentoIdentidad);
        log.debug("Validacion de cliente finalizada documento={} existe={}",
                enmascararDocumento(documentoIdentidad), existe);
        return existe;
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
