package br.umc.caronas.repository;

import br.umc.caronas.model.Carona;
import br.umc.caronas.model.Reserva;
import br.umc.caronas.model.StatusReserva;
import br.umc.caronas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Regra 6: impede reservar duas vezes a mesma carona enquanto houver reserva ativa.
    boolean existsByCaronaAndPassageiroAndStatusReservaIn(Carona carona,
                                                         Usuario passageiro,
                                                         Collection<StatusReserva> status);

    List<Reserva> findByPassageiroOrderByDataSolicitacaoDesc(Usuario passageiro);

    List<Reserva> findByCaronaOrderByDataSolicitacaoAsc(Carona carona);

    List<Reserva> findByCaronaAndStatusReservaIn(Carona carona, Collection<StatusReserva> status);

    Optional<Reserva> findFirstByCaronaAndPassageiroOrderByDataSolicitacaoDesc(Carona carona, Usuario passageiro);

    @Query("""
            SELECT AVG(r.notaMotorista) FROM Reserva r
            JOIN r.carona c WHERE c.motorista.id = :motoristaId AND r.notaMotorista IS NOT NULL
            """)
    Double mediaNotasDoMotorista(@Param("motoristaId") Long motoristaId);
}
