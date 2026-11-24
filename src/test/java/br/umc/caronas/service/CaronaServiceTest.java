package br.umc.caronas.service;

import br.umc.caronas.config.CampusProperties;
import br.umc.caronas.config.MogiAreaProperties;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CaronaServiceTest {

    private static final double LAT_UMC = -23.516962;
    private static final double LON_UMC = -46.182685;

    private CaronaRepository caronas;
    private ReservaRepository reservas;
    private VeiculoService veiculoService;
    private CaronaService service;

    private Usuario motorista;
    private Veiculo veiculo;

    @BeforeEach
    void preparar() {
        caronas = mock(CaronaRepository.class);
        reservas = mock(ReservaRepository.class);
        veiculoService = mock(VeiculoService.class);
        CampusService campus =
                new CampusService(new CampusProperties("UMC - Campus Mogi das Cruzes", LAT_UMC, LON_UMC, 1000));
        MogiAreaService mogi = new MogiAreaService(
                new MogiAreaProperties(-23.62, -23.42, -46.35, -46.02));
        service = new CaronaService(caronas, reservas, veiculoService, campus, mogi);

        motorista = new Usuario();
        motorista.setId(1L);
        veiculo = new Veiculo();
        veiculo.setId(5L);
        veiculo.setProprietario(motorista);

        when(veiculoService.buscarDoProprietario(5L, motorista)).thenReturn(veiculo);
        when(caronas.save(any(Carona.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private CaronaForm form(SentidoCarona sentido, double lat, double lon, String destino) {
        CaronaForm form = new CaronaForm();
        form.setSentido(sentido);
        form.setLatitudePartida(lat);
        form.setLongitudePartida(lon);
        form.setDestino(destino);
        form.setDataHoraSaida(LocalDateTime.now().plusDays(1));
        form.setVagasTotais(3);
        form.setVeiculoId(5L);
        return form;
    }

    private Carona carona(StatusCarona status) {
        Carona carona = new Carona();
        carona.setId(10L);
        carona.setMotorista(motorista);
        carona.setVagasTotais(3);
        carona.setVagasDisponiveis(3);
        carona.setStatusCarona(status);
        carona.setDataHoraSaida(LocalDateTime.now().plusDays(1));
        when(caronas.findById(10L)).thenReturn(Optional.of(carona));
        return carona;
    }

    // ---- criar ----

    @Test
    void caronaNasceCriadaComTodasAsVagasLivres() {
        Carona criada = service.criar(form(SentidoCarona.PARA_UMC, -23.55, -46.30, null), motorista);

        assertEquals(StatusCarona.CRIADA, criada.getStatusCarona());
        assertEquals(3, criada.getVagasTotais());
        assertEquals(3, criada.getVagasDisponiveis());
        assertEquals(veiculo, criada.getVeiculo());
        assertEquals(motorista, criada.getMotorista());
    }

    @Test
    void caronaParaAUmcTemOCampusComoDestino() {
        Carona criada = service.criar(form(SentidoCarona.PARA_UMC, -23.55, -46.30, "qualquer coisa"), motorista);

        assertEquals("UMC - Campus Mogi das Cruzes", criada.getDestino());
    }

    @Test
    void caronaParaAUmcRejeitaPartidaForaDeMogi() {
        CaronaForm fora = form(SentidoCarona.PARA_UMC, -23.5505, -46.6333, null);

        assertThrows(RegraNegocioException.class, () -> service.criar(fora, motorista));
        verify(caronas, never()).save(any());
    }

    @Test
    void caronaSaindoDaUmcExigePartidaNoCampus() {
        CaronaForm longe = form(SentidoCarona.SAINDO_DA_UMC, -23.55, -46.30, "Suzano");

        assertThrows(RegraNegocioException.class, () -> service.criar(longe, motorista));
        verify(caronas, never()).save(any());
    }

    @Test
    void caronaSaindoDaUmcAceitaPartidaNoCampus() {
        Carona criada = service.criar(form(SentidoCarona.SAINDO_DA_UMC, LAT_UMC, LON_UMC, " Suzano "), motorista);

        assertEquals("Suzano", criada.getDestino());
    }

    @Test
    void caronaSaindoDaUmcExigeDestino() {
        CaronaForm semDestino = form(SentidoCarona.SAINDO_DA_UMC, LAT_UMC, LON_UMC, "   ");

        assertThrows(RegraNegocioException.class, () -> service.criar(semDestino, motorista));
    }

    @Test
    void veiculoDeOutraPessoaNaoPodeSerUsado() {
        when(veiculoService.buscarDoProprietario(5L, motorista))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "de outra pessoa"));

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.criar(form(SentidoCarona.PARA_UMC, -23.55, -46.30, null), motorista));
        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
        verify(caronas, never()).save(any());
    }

    // ---- status ----

    @Test
    void fluxoCriadaEmAndamentoConcluida() {
        Carona carona = carona(StatusCarona.CRIADA);
        carona.setDataHoraSaida(LocalDateTime.now().minusMinutes(1));

        service.iniciar(10L, motorista);
        assertEquals(StatusCarona.EM_ANDAMENTO, carona.getStatusCarona());

        service.concluir(10L, motorista);
        assertEquals(StatusCarona.CONCLUIDA, carona.getStatusCarona());
    }

    @Test
    void naoIniciaAntesDoHorarioProgramado() {
        Carona carona = carona(StatusCarona.CRIADA);
        carona.setDataHoraSaida(LocalDateTime.now().plusHours(2));

        assertThrows(RegraNegocioException.class, () -> service.iniciar(10L, motorista));
        assertEquals(StatusCarona.CRIADA, carona.getStatusCarona());
    }

    @Test
    void naoConcluiCaronaQueNaoEstaEmAndamento() {
        carona(StatusCarona.CRIADA);

        assertThrows(RegraNegocioException.class, () -> service.concluir(10L, motorista));
    }

    @Test
    void soCancelaCaronaAindaAberta() {
        carona(StatusCarona.EM_ANDAMENTO);

        assertThrows(RegraNegocioException.class, () -> service.cancelar(10L, motorista));
    }

    @Test
    void soOMotoristaAlteraACarona() {
        carona(StatusCarona.CRIADA);
        Usuario outro = new Usuario();
        outro.setId(9L);

        ResponseStatusException erro =
                assertThrows(ResponseStatusException.class, () -> service.cancelar(10L, outro));
        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
    }

    @Test
    void cancelarACaronaEncerraAsReservasEDevolveAsVagas() {
        Carona carona = carona(StatusCarona.CRIADA);
        carona.setVagasDisponiveis(1);

        Reserva aceita = reservaDe(carona, StatusReserva.ACEITA);
        Reserva aceita2 = reservaDe(carona, StatusReserva.ACEITA);
        Reserva pendente = reservaDe(carona, StatusReserva.PENDENTE);
        when(reservas.findByCaronaAndStatusReservaIn(any(Carona.class), anyCollection()))
                .thenReturn(List.of(aceita, aceita2, pendente));

        service.cancelar(10L, motorista);

        assertEquals(StatusCarona.CANCELADA, carona.getStatusCarona());
        assertEquals(3, carona.getVagasDisponiveis());
        assertEquals(StatusReserva.CANCELADA, aceita.getStatusReserva());
        assertEquals(StatusReserva.CANCELADA, aceita2.getStatusReserva());
        assertEquals(StatusReserva.CANCELADA, pendente.getStatusReserva());
    }

    private Reserva reservaDe(Carona carona, StatusReserva status) {
        Reserva reserva = new Reserva();
        reserva.setCarona(carona);
        reserva.setStatusReserva(status);
        return reserva;
    }
}
