package br.umc.caronas.model;

import br.umc.caronas.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaronaTest {

    private Carona caronaComVagas(int totais, int disponiveis) {
        Carona carona = new Carona();
        carona.setVagasTotais(totais);
        carona.setVagasDisponiveis(disponiveis);
        carona.setDataHoraSaida(LocalDateTime.now().plusDays(1));
        return carona;
    }

    @Test
    void ocuparVagaDecrementaAteZero() {
        Carona carona = caronaComVagas(2, 2);

        carona.ocuparVaga();
        carona.ocuparVaga();

        assertEquals(0, carona.getVagasDisponiveis());
    }

    @Test
    void vagasDisponiveisNuncaFicamNegativas() {
        Carona carona = caronaComVagas(1, 0);

        assertThrows(RegraNegocioException.class, carona::ocuparVaga);
        assertEquals(0, carona.getVagasDisponiveis());
    }

    @Test
    void liberarVagaIncrementa() {
        Carona carona = caronaComVagas(3, 1);

        carona.liberarVaga();

        assertEquals(2, carona.getVagasDisponiveis());
    }

    @Test
    void vagasDisponiveisNuncaPassamDoTotal() {
        Carona carona = caronaComVagas(3, 3);

        assertThrows(RegraNegocioException.class, carona::liberarVaga);
        assertEquals(3, carona.getVagasDisponiveis());
    }

    @Test
    void soEstaAbertaQuandoCriada() {
        Carona carona = caronaComVagas(3, 3);
        carona.setStatusCarona(StatusCarona.CRIADA);
        assertTrue(carona.estaAberta());

        carona.setStatusCarona(StatusCarona.CANCELADA);
        assertFalse(carona.estaAberta());
    }

    @Test
    void jaSaiuQuandoOHorarioPassou() {
        Carona carona = caronaComVagas(3, 3);
        assertFalse(carona.jaSaiu());

        carona.setDataHoraSaida(LocalDateTime.now().minusMinutes(1));
        assertTrue(carona.jaSaiu());
    }
}
