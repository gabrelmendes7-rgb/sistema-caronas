package br.umc.caronas.repository;

import br.umc.caronas.model.Carona;
import br.umc.caronas.model.Reserva;
import br.umc.caronas.model.StatusReserva;
import br.umc.caronas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Regra 6: impede reservar duas vezes a mesma carona enquanto houver reserva ativa.
    boolean existsByCaronaAndPassageiroAndStatusReservaIn(Carona carona,
                                                         Usuario passageiro,
                                                         Collection<StatusReserva> status);

    List<Reserva> findByPassageiroOrderByDataSolicitacaoDesc(Usuario passageiro);

    List<Reserva> findByCaronaOrderByDataSolicitacaoAsc(Carona carona);

    List<Reserva> findByCaronaAndStatusReservaIn(Carona carona, Collection<StatusReserva> status);
}
