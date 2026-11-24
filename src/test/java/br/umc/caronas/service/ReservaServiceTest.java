package br.umc.caronas.service;

import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Carona;
import br.umc.caronas.model.Reserva;
import br.umc.caronas.model.StatusCarona;
import br.umc.caronas.model.StatusReserva;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.repository.ReservaRepository;
import br.umc.caronas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReservaServiceTest {

    private ReservaRepository reservas;
    private UsuarioRepository usuarios;
    private CaronaService caronaService;
    private ReservaService service;

    private Usuario motorista;
    private Usuario passageiro;
    private Carona carona;

    @BeforeEach
    void preparar() {
        reservas = mock(ReservaRepository.class);
        usuarios = mock(UsuarioRepository.class);
        caronaService = mock(CaronaService.class);
        service = new ReservaService(reservas, caronaService, usuarios);

        motorista = usuario(1L);
        passageiro = usuario(2L);

        carona = new Carona();
        carona.setId(10L);
        carona.setMotorista(motorista);
        carona.setVagasTotais(2);
        carona.setVagasDisponiveis(2);
        carona.setStatusCarona(StatusCarona.CRIADA);
        carona.setDataHoraSaida(LocalDateTime.now().plusDays(1));

        when(caronaService.buscar(10L)).thenReturn(carona);
        when(reservas.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Usuario usuario(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        return usuario;
    }

    private Reserva reserva(StatusReserva status) {
        Reserva reserva = new Reserva();
        reserva.setId(99L);
        reserva.setCarona(carona);
        reserva.setPassageiro(passageiro);
        reserva.setStatusReserva(status);
        when(reservas.findById(99L)).thenReturn(Optional.of(reserva));
        return reserva;
    }

    // ---- solicitar (regra 6) ----

    @Test
    void solicitarCriaReservaPendenteSemOcuparVaga() {
        Reserva criada = service.solicitar(10L, passageiro);

        assertEquals(StatusReserva.PENDENTE, criada.getStatusReserva());
        assertEquals(2, carona.getVagasDisponiveis());
    }

    @Test
    void motoristaNaoPodeReservarAPropriaCarona() {
        assertThrows(RegraNegocioException.class, () -> service.solicitar(10L, motorista));
        verify(reservas, never()).save(any());
    }

    @Test
    void passageiroNaoPodeReservarDuasVezesAMesmaCarona() {
        when(reservas.existsByCaronaAndPassageiroAndStatusReservaIn(any(), any(), anyCollection()))
                .thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.solicitar(10L, passageiro));
        verify(reservas, never()).save(any());
    }

    @Test
    void naoReservaCaronaCancelada() {
        carona.setStatusCarona(StatusCarona.CANCELADA);

        assertThrows(RegraNegocioException.class, () -> service.solicitar(10L, passageiro));
    }

    @Test
    void naoReservaCaronaQueJaSaiu() {
        carona.setDataHoraSaida(LocalDateTime.now().minusMinutes(5));

        assertThrows(RegraNegocioException.class, () -> service.solicitar(10L, passageiro));
    }

    // ---- aceitar e recusar (regra 5) ----

    @Test
    void aceitarOcupaUmaVaga() {
        Reserva reserva = reserva(StatusReserva.PENDENTE);

        service.aceitar(99L, motorista);

        assertEquals(StatusReserva.ACEITA, reserva.getStatusReserva());
        assertEquals(1, carona.getVagasDisponiveis());
    }

    @Test
    void naoAceitaQuandoNaoHaVagas() {
        carona.setVagasDisponiveis(0);
        Reserva reserva = reserva(StatusReserva.PENDENTE);

        assertThrows(RegraNegocioException.class, () -> service.aceitar(99L, motorista));
        assertEquals(StatusReserva.PENDENTE, reserva.getStatusReserva());
        assertEquals(0, carona.getVagasDisponiveis());
    }

    @Test
    void soOMotoristaDaCaronaPodeAceitar() {
        reserva(StatusReserva.PENDENTE);

        ResponseStatusException erro =
                assertThrows(ResponseStatusException.class, () -> service.aceitar(99L, usuario(7L)));
        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
    }

    @Test
    void naoAceitaReservaQueNaoEstaPendente() {
        reserva(StatusReserva.RECUSADA);

        assertThrows(RegraNegocioException.class, () -> service.aceitar(99L, motorista));
    }

    @Test
    void recusarNaoMexeNasVagas() {
        Reserva reserva = reserva(StatusReserva.PENDENTE);

        service.recusar(99L, motorista);

        assertEquals(StatusReserva.RECUSADA, reserva.getStatusReserva());
        assertEquals(2, carona.getVagasDisponiveis());
    }

    // ---- cancelar (regra 5) ----

    @Test
    void cancelarReservaAceitaDevolveAVaga() {
        carona.setVagasDisponiveis(1);
        Reserva reserva = reserva(StatusReserva.ACEITA);

        service.cancelar(99L, passageiro);

        assertEquals(StatusReserva.CANCELADA, reserva.getStatusReserva());
        assertEquals(2, carona.getVagasDisponiveis());
    }

    @Test
    void cancelarReservaPendenteNaoDevolveVaga() {
        Reserva reserva = reserva(StatusReserva.PENDENTE);

        service.cancelar(99L, passageiro);

        assertEquals(StatusReserva.CANCELADA, reserva.getStatusReserva());
        assertEquals(2, carona.getVagasDisponiveis());
    }

    @Test
    void soOPassageiroPodeCancelarAReserva() {
        reserva(StatusReserva.ACEITA);

        ResponseStatusException erro =
                assertThrows(ResponseStatusException.class, () -> service.cancelar(99L, usuario(7L)));
        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
    }

    @Test
    void naoCancelaReservaJaEncerrada() {
        reserva(StatusReserva.CANCELADA);

        assertThrows(RegraNegocioException.class, () -> service.cancelar(99L, passageiro));
    }

    @Test
    void passageiroAvaliaMotoristaAposCaronaConcluida() {
        carona.setStatusCarona(StatusCarona.CONCLUIDA);
        Reserva reserva = reserva(StatusReserva.ACEITA);
        when(reservas.mediaNotasDoMotorista(1L)).thenReturn(4.0);

        service.avaliarMotorista(99L, passageiro, 4);

        assertEquals(4, reserva.getNotaMotorista());
        assertEquals(4.0, motorista.getAvaliacao());
        verify(usuarios).save(motorista);
    }

    @Test
    void naoAvaliaCaronaAindaAberta() {
        Reserva reserva = reserva(StatusReserva.ACEITA);

        assertThrows(RegraNegocioException.class, () -> service.avaliarMotorista(99L, passageiro, 5));
        verify(usuarios, never()).save(any());
    }

    @Test
    void naoAvaliaDuasVezes() {
        carona.setStatusCarona(StatusCarona.CONCLUIDA);
        Reserva reserva = reserva(StatusReserva.ACEITA);
        reserva.setNotaMotorista(3);

        assertThrows(RegraNegocioException.class, () -> service.avaliarMotorista(99L, passageiro, 5));
    }
}
