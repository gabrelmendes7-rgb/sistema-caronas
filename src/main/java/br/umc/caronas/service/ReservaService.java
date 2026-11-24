package br.umc.caronas.service;

import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Carona;
import br.umc.caronas.model.Reserva;
import br.umc.caronas.model.StatusCarona;
import br.umc.caronas.model.StatusReserva;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.repository.ReservaRepository;
import br.umc.caronas.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ReservaService {

    private static final Set<StatusReserva> ATIVAS = Set.of(StatusReserva.PENDENTE, StatusReserva.ACEITA);

    private final ReservaRepository reservas;
    private final CaronaService caronaService;
    private final UsuarioRepository usuarios;

    public ReservaService(ReservaRepository reservas,
                          CaronaService caronaService,
                          UsuarioRepository usuarios) {
        this.reservas = reservas;
        this.caronaService = caronaService;
        this.usuarios = usuarios;
    }

    /** Passageiro pede uma vaga. A reserva nasce PENDENTE e ainda não ocupa vaga. */
    @Transactional
    public Reserva solicitar(Long caronaId, Usuario passageiro) {
        Carona carona = caronaService.buscar(caronaId);

        // Regra 6: não pode reservar a própria carona.
        if (carona.getMotorista().getId().equals(passageiro.getId())) {
            throw new RegraNegocioException("Você não pode reservar a sua própria carona");
        }
        if (!carona.estaAberta() || carona.jaSaiu()) {
            throw new RegraNegocioException("Esta carona não está mais aberta para reservas");
        }
        // Regra 6: não pode reservar duas vezes a mesma carona.
        if (reservas.existsByCaronaAndPassageiroAndStatusReservaIn(carona, passageiro, ATIVAS)) {
            throw new RegraNegocioException("Você já tem uma reserva ativa nesta carona");
        }

        Reserva reserva = new Reserva();
        reserva.setCarona(carona);
        reserva.setPassageiro(passageiro);
        reserva.setDataSolicitacao(LocalDateTime.now());
        reserva.setStatusReserva(StatusReserva.PENDENTE);
        return reservas.save(reserva);
    }

    /** Motorista aceita: a reserva vira ACEITA e a carona perde uma vaga (regra 5). */
    @Transactional
    public void aceitar(Long reservaId, Usuario motorista) {
        Reserva reserva = buscarDoMotorista(reservaId, motorista);
        Carona carona = reserva.getCarona();
        if (reserva.getStatusReserva() != StatusReserva.PENDENTE) {
            throw new RegraNegocioException("Só é possível aceitar uma solicitação pendente");
        }
        if (!carona.estaAberta()) {
            throw new RegraNegocioException("A carona não está mais aberta");
        }
        carona.ocuparVaga();
        reserva.setStatusReserva(StatusReserva.ACEITA);
    }

    /** Recusar nunca mexe nas vagas, porque a reserva pendente não ocupava nenhuma. */
    @Transactional
    public void recusar(Long reservaId, Usuario motorista) {
        Reserva reserva = buscarDoMotorista(reservaId, motorista);
        if (reserva.getStatusReserva() != StatusReserva.PENDENTE) {
            throw new RegraNegocioException("Só é possível recusar uma solicitação pendente");
        }
        reserva.setStatusReserva(StatusReserva.RECUSADA);
    }

    /** Passageiro cancela. Só devolve a vaga se a reserva estava ACEITA (regra 5). */
    @Transactional
    public void cancelar(Long reservaId, Usuario passageiro) {
        Reserva reserva = buscar(reservaId);
        if (!reserva.getPassageiro().getId().equals(passageiro.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Só o passageiro pode cancelar a própria reserva");
        }
        if (!reserva.estaAtiva()) {
            throw new RegraNegocioException("Esta reserva já foi encerrada");
        }
        Carona carona = reserva.getCarona();
        if (!carona.estaAberta()) {
            throw new RegraNegocioException("A carona já saiu ou foi encerrada");
        }
        if (reserva.getStatusReserva() == StatusReserva.ACEITA) {
            carona.liberarVaga();
        }
        reserva.setStatusReserva(StatusReserva.CANCELADA);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarDoPassageiro(Usuario passageiro) {
        return reservas.findByPassageiroOrderByDataSolicitacaoDesc(passageiro);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarDaCarona(Carona carona) {
        return reservas.findByCaronaOrderByDataSolicitacaoAsc(carona);
    }

    @Transactional(readOnly = true)
    public boolean temReservaAtiva(Carona carona, Usuario passageiro) {
        return reservas.existsByCaronaAndPassageiroAndStatusReservaIn(carona, passageiro, ATIVAS);
    }

    @Transactional(readOnly = true)
    public Long caronaIdDa(Long reservaId) {
        return buscar(reservaId).getCarona().getId();
    }

    @Transactional(readOnly = true)
    public Reserva buscarReservaDoPassageiro(Carona carona, Usuario passageiro) {
        return reservas.findFirstByCaronaAndPassageiroOrderByDataSolicitacaoDesc(carona, passageiro)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean podeAvaliarMotorista(Reserva reserva) {
        if (reserva == null) {
            return false;
        }
        Carona carona = reserva.getCarona();
        return carona.getStatusCarona() == StatusCarona.CONCLUIDA
                && reserva.getStatusReserva() == StatusReserva.ACEITA
                && reserva.getNotaMotorista() == null;
    }

  /** Passageiro avalia o motorista após a carona concluída (1 nota por reserva aceita). */
    @Transactional
    public void avaliarMotorista(Long reservaId, Usuario passageiro, int nota) {
        if (nota < 1 || nota > 5) {
            throw new RegraNegocioException("A nota deve ser de 1 a 5");
        }
        Reserva reserva = buscar(reservaId);
        if (!reserva.getPassageiro().getId().equals(passageiro.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Só o passageiro pode avaliar esta viagem");
        }
        if (!podeAvaliarMotorista(reserva)) {
            throw new RegraNegocioException("Esta reserva não está elegível para avaliação");
        }
        reserva.setNotaMotorista(nota);
        reservas.save(reserva);
        Usuario motorista = reserva.getCarona().getMotorista();
        Double media = reservas.mediaNotasDoMotorista(motorista.getId());
        if (media != null) {
            motorista.setAvaliacao(Math.round(media * 10.0) / 10.0);
            usuarios.save(motorista);
        }
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Reserva não encontrada"));
    }

    /** Só o motorista da carona decide sobre as solicitações dela (proteção contra IDOR). */
    private Reserva buscarDoMotorista(Long id, Usuario motorista) {
        Reserva reserva = buscar(id);
        if (!reserva.getCarona().getMotorista().getId().equals(motorista.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Só o motorista da carona pode decidir esta solicitação");
        }
        return reserva;
    }
}
