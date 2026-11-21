package br.umc.caronas.service;

import br.umc.caronas.config.CampusProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CampusServiceTest {

    private final CampusService service =
            new CampusService(new CampusProperties("UMC - Campus Mogi das Cruzes", -23.5217, -46.1886, 1000));

    @Test
    void oProprioCampusEstaDentroDoRaio() {
        assertTrue(service.estaNoCampus(-23.5217, -46.1886));
    }

    @Test
    void pontoPertoDoCampusEstaDentroDoRaio() {
        // cerca de 400 m ao norte
        assertTrue(service.estaNoCampus(-23.5181, -46.1886));
    }

    @Test
    void pontoLongeDoCampusEstaFora() {
        // centro de São Paulo, dezenas de quilômetros de distância
        assertFalse(service.estaNoCampus(-23.5505, -46.6333));
    }

    @Test
    void haversineCalculaUmGrauDeLatitudeComo111Km() {
        double metros = CampusService.haversine(0, 0, 1, 0);

        assertEquals(111_195, metros, 100);
    }
}
