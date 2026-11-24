package br.umc.caronas.service;

import br.umc.caronas.config.MogiAreaProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MogiAreaServiceTest {

    private final MogiAreaService service = new MogiAreaService(
            new MogiAreaProperties(-23.62, -23.42, -46.35, -46.02));

    @Test
    void centroDeMogiEstaDentro() {
        assertTrue(service.dentroDeMogi(-23.52, -46.20));
    }

    @Test
    void campusEstaDentroDoRetangulo() {
        assertTrue(service.dentroDeMogi(-23.516962, -46.182685));
    }

    @Test
    void saoPauloCentroEstaFora() {
        assertFalse(service.dentroDeMogi(-23.5505, -46.6333));
    }
}
