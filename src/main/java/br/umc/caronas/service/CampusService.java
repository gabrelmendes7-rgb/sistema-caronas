package br.umc.caronas.service;

import br.umc.caronas.config.CampusProperties;
import org.springframework.stereotype.Service;

/**
 * Regra de exclusividade da UMC: confere se uma coordenada está dentro do raio do campus.
 */
@Service
public class CampusService {

    private static final double RAIO_DA_TERRA_METROS = 6_371_000;

    private final CampusProperties campus;

    public CampusService(CampusProperties campus) {
        this.campus = campus;
    }

    public CampusProperties getCampus() {
        return campus;
    }

    public boolean estaNoCampus(double latitude, double longitude) {
        return distanciaDoCampusEmMetros(latitude, longitude) <= campus.raioMetros();
    }

    public double distanciaDoCampusEmMetros(double latitude, double longitude) {
        return haversine(campus.latitude(), campus.longitude(), latitude, longitude);
    }

    /** Distância entre dois pontos da superfície da Terra (fórmula de Haversine). */
    static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return RAIO_DA_TERRA_METROS * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
