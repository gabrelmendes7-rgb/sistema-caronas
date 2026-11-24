package br.umc.caronas.service;

import br.umc.caronas.config.MogiAreaProperties;
import org.springframework.stereotype.Service;

@Service
public class MogiAreaService {

    private final MogiAreaProperties area;

    public MogiAreaService(MogiAreaProperties area) {
        this.area = area;
    }

    public MogiAreaProperties getArea() {
        return area;
    }

    public boolean dentroDeMogi(double latitude, double longitude) {
        return latitude >= area.latMin() && latitude <= area.latMax()
                && longitude >= area.lngMin() && longitude <= area.lngMax();
    }
}
