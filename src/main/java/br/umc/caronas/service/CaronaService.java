package br.umc.caronas.service;

import br.umc.caronas.dto.CaronaForm;
import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Carona;
import br.umc.caronas.model.Reserva;
import br.umc.caronas.model.SentidoCarona;
import br.umc.caronas.model.StatusCarona;
import br.umc.caronas.model.StatusReserva;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.model.Veiculo;
import br.umc.caronas.repository.CaronaRepository;
import br.umc.caronas.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CaronaService {

    private static final Set<StatusReserva> RESERVAS_ATIVAS =
            Set.of(StatusReserva.PENDENTE, StatusReserva.ACEITA);

    private final CaronaRepository caronas;
    private final ReservaRepository reservas;
    private final VeiculoService veiculoService;
    private final CampusService campusService;
    private final MogiAreaService mogiAreaService;

    public CaronaService(CaronaRepository caronas,
                         ReservaRepository reservas,
                         VeiculoService veiculoService,
                         CampusService campusService,
                         MogiAreaService mogiAreaService) {
        this.caronas = caronas;
        this.reservas = reservas;
        this.veiculoService = veiculoService;
        this.campusService = campusService;
        this.mogiAreaService = mogiAreaService;
    }

    @Transactional
    public Carona criar(CaronaForm form, Usuario motorista) {
        LocalDateTime saida = form.getDataHoraSaida();
        if (saida == null || !saida.isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException("A saída deve ser em uma data e hora futuras");
        }
        if (saida.isAfter(LocalDateTime.now().plusDays(15))) {
            throw new RegraNegocioException("A saída não pode ser mais de 15 dias no futuro");
        }

        // Regra 2: o veículo precisa existir e pertencer ao motorista (senão 404/403).
        Veiculo veiculo = veiculoService.buscarDoProprietario(form.getVeiculoId(), motorista);

        Carona carona = new Carona();
        carona.setSentido(form.getSentido());
        carona.setLatitudePartida(form.getLatitudePartida());
        carona.setLongitudePartida(form.getLongitudePartida());
        aplicarRegraDaUmc(carona, form);
        carona.setDataHoraSaida(form.getDataHoraSaida());
        carona.setVagasTotais(form.getVagasTotais());
        carona.setVagasDisponiveis(form.getVagasTotais());
        carona.setStatusCarona(StatusCarona.CRIADA);
        carona.setMotorista(motorista);
        carona.setVeiculo(veiculo);
        return caronas.save(carona);
    }

    /**
     * Regra 3: a carona só existe se o destino ou a origem for a UMC.
     * PARA_UMC: o destino é o campus. SAINDO_DA_UMC: a partida precisa estar no raio do campus.
     */
    private void aplicarRegraDaUmc(Carona carona, CaronaForm form) {
        if (form.getSentido() == SentidoCarona.PARA_UMC) {
            if (!mogiAreaService.dentroDeMogi(form.getLatitudePartida(), form.getLongitudePartida())) {
                throw new RegraNegocioException(
                        "Para ir à UMC, o ponto de partida precisa estar em Mogi das Cruzes");
            }
            carona.setDestino(campusService.getCampus().nome());
            return;
        }
        if (!campusService.estaNoCampus(form.getLatitudePartida(), form.getLongitudePartida())) {
            throw new RegraNegocioException(
                    "Para sair da UMC, o ponto de partida precisa estar no campus (raio de "
                            + Math.round(campusService.getCampus().raioMetros()) + " m)");
        }
        String destino = form.getDestino() == null ? "" : form.getDestino().trim();
        if (destino.isEmpty()) {
            throw new RegraNegocioException("Informe o destino da carona");
        }
        carona.setDestino(destino);
    }

    @Transactional(readOnly = true)
    public List<Carona> buscarDisponiveis(String destino) {
        String filtro = destino == null ? "" : destino.trim();
        return caronas.buscarDisponiveis(StatusCarona.CRIADA, LocalDateTime.now(), filtro);
    }

    @Transactional(readOnly = true)
    public List<Carona> listarDoMotorista(Usuario motorista) {
        return caronas.findByMotoristaOrderByDataHoraSaidaDesc(motorista);
    }

    @Transactional(readOnly = true)
    public Carona buscar(Long id) {
        return caronas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Carona não encontrada"));
    }

    @Transactional(readOnly = true)
    public boolean podeIniciar(Carona carona) {
        if (carona.getStatusCarona() != StatusCarona.CRIADA) {
            return false;
        }
        return !carona.getDataHoraSaida().isAfter(LocalDateTime.now());
    }

    @Transactional
    public void iniciar(Long id, Usuario motorista) {
        Carona carona = buscarDoMotorista(id, motorista);
        if (carona.getStatusCarona() != StatusCarona.CRIADA) {
            throw new RegraNegocioException("Só é possível iniciar uma carona que ainda está aberta");
        }
        if (carona.getDataHoraSaida().isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException(
                    "Só é possível iniciar a carona a partir de "
                            + carona.getDataHoraSaida().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }
        carona.setStatusCarona(StatusCarona.EM_ANDAMENTO);
    }

    @Transactional
    public void concluir(Long id, Usuario motorista) {
        Carona carona = buscarDoMotorista(id, motorista);
        if (carona.getStatusCarona() != StatusCarona.EM_ANDAMENTO) {
            throw new RegraNegocioException("Só é possível concluir uma carona que está em andamento");
        }
        carona.setStatusCarona(StatusCarona.CONCLUIDA);
    }

    @Transactional
    public void cancelar(Long id, Usuario motorista) {
        Carona carona = buscarDoMotorista(id, motorista);
        if (carona.getStatusCarona() != StatusCarona.CRIADA) {
            throw new RegraNegocioException("Só é possível cancelar uma carona que ainda está aberta");
        }
        // Encerra as reservas ativas e devolve as vagas: a carona cancelada termina com todas livres.
        for (Reserva reserva : reservas.findByCaronaAndStatusReservaIn(carona, RESERVAS_ATIVAS)) {
            if (reserva.getStatusReserva() == StatusReserva.ACEITA) {
                carona.liberarVaga();
            }
            reserva.setStatusReserva(StatusReserva.CANCELADA);
        }
        carona.setStatusCarona(StatusCarona.CANCELADA);
    }

    /** Confere o dono da carona: quem não é o motorista recebe 403 (proteção contra IDOR). */
    Carona buscarDoMotorista(Long id, Usuario motorista) {
        Carona carona = buscar(id);
        if (!carona.getMotorista().getId().equals(motorista.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Só o motorista pode alterar esta carona");
        }
        return carona;
    }
}
