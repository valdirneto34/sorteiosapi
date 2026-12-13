package io.github.valdirneto34.sorteiosapi.infra.repository;

import io.github.valdirneto34.sorteiosapi.domain.entity.Ganhador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GanhadorRepository extends JpaRepository<Ganhador, UUID> {
    List<Ganhador> findByCampanhaId(UUID campanhaId);

    boolean existsByCampanhaId(UUID campanhaId);
}
