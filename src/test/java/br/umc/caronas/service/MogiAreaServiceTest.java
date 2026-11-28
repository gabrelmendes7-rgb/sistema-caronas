package br.umc.caronas.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MogiAreaServiceTest {

    private final MogiAreaService service = new MogiAreaService();

    @Test
    void centroDeMogiEstaDentro() {
        assertTrue(service.dentroDeMogi(-23.5225, -46.1883));
    }

    @Test
    void campusEstaDentroDoMunicipio() {
        assertTrue(service.dentroDeMogi(-23.516962, -46.182685));
    }

    @Test
    void suzanoEstaFora() {
        assertFalse(service.dentroDeMogi(-23.5428, -46.3108));
    }

    @Test
    void poaEstaFora() {
        assertFalse(service.dentroDeMogi(-23.528, -46.345));
    }

    @Test
    void saoPauloCentroEstaFora() {
        assertFalse(service.dentroDeMogi(-23.5505, -46.6333));
    }
}
