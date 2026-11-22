package br.umc.caronas.service;

import br.umc.caronas.config.CampusProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CampusServiceTest {

    private final CampusService service =
            new CampusService(new CampusProperties(
                    "UMC - Universidade de Mogi das Cruzes (Campus Sede)", -23.516962, -46.182685, 1000));

    @Test
    void oProprioCampusEstaDentroDoRaio() {
        assertTrue(service.estaNoCampus(-23.516962, -46.182685));
    }

    @Test
    void pontoPertoDoCampusEstaDentroDoRaio() {
        // Estação Estudantes (CPTM), ao lado do campus
        assertTrue(service.estaNoCampus(-23.515338, -46.184004));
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
