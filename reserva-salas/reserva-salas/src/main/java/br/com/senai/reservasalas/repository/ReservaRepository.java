package br.com.senai.reservasalas.repository;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Filtros da listagem: consultas derivadas do nome do método
    List<Reserva> findBySalaIdOrderByIdAsc(Long salaId);

    List<Reserva> findByStatusOrderByIdAsc(StatusReserva status);

    List<Reserva> findBySalaIdAndStatusOrderByIdAsc(Long salaId, StatusReserva status);

    // Conflito: mesma sala, status AGENDADA e os períodos se cruzam.
    // Dois períodos se cruzam quando: inicioExistente < fimNovo  E  fimExistente > inicioNovo
    // (usar < e > estritos faz 12:00-14:00 NÃO conflitar com 14:00-16:00)
    @Query("""
            SELECT COUNT(r) > 0 FROM Reserva r
            WHERE r.sala.id = :salaId
              AND r.status = :status
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
            """)
    boolean existeConflito(@Param("salaId") Long salaId,
                           @Param("status") StatusReserva status,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

    // Mesma consulta, mas ignorando a própria reserva (usada no PUT)
    @Query("""
            SELECT COUNT(r) > 0 FROM Reserva r
            WHERE r.sala.id = :salaId
              AND r.status = :status
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
              AND r.id <> :idIgnorado
            """)
    boolean existeConflitoIgnorando(@Param("salaId") Long salaId,
                                    @Param("status") StatusReserva status,
                                    @Param("inicio") LocalDateTime inicio,
                                    @Param("fim") LocalDateTime fim,
                                    @Param("idIgnorado") Long idIgnorado);
}
