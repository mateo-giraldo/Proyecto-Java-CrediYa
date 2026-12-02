package com.crediya.solicitudes.infrastructure.adapter.out.persistence.adapter;

import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.TipoPrestamoEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.mapper.SolicitudPersistenceMapper;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataTipoPrestamoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaTipoPrestamoRepositoryAdapter implements TipoPrestamoRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(JpaTipoPrestamoRepositoryAdapter.class);

    private final SpringDataTipoPrestamoRepository springDataTipoPrestamoRepository;

    public JpaTipoPrestamoRepositoryAdapter(SpringDataTipoPrestamoRepository springDataTipoPrestamoRepository) {
        this.springDataTipoPrestamoRepository = springDataTipoPrestamoRepository;
    }

    @Override
    public Optional<TipoPrestamo> buscarPorIdentificador(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return Optional.empty();
        }

        String valor = identificador.trim();
        Optional<TipoPrestamoEntity> tipoPrestamo = buscarPorId(valor)
                .or(() -> springDataTipoPrestamoRepository.findByCodigoIgnoreCase(valor));

        tipoPrestamo.ifPresent(tipo -> log.debug("Tipo de prestamo encontrado codigo={} activo={}",
                tipo.getCodigo(), tipo.isActivo()));

        return tipoPrestamo.map(SolicitudPersistenceMapper::aDominio);
    }

    private Optional<TipoPrestamoEntity> buscarPorId(String valor) {
        if (valor.isEmpty() || !valor.chars().allMatch(Character::isDigit)) {
            return Optional.empty();
        }
        try {
            return springDataTipoPrestamoRepository.findById(Long.valueOf(valor));
        } catch (NumberFormatException ex) {
            // Un numero fuera del rango de Long simplemente no existe como tipo de prestamo.
            return Optional.empty();
        }
    }
}
