package br.umc.caronas.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Limite do município de Mogi das Cruzes pela malha do IBGE (código 3530607).
 * O retângulo antigo incluía Suzano e outras cidades vizinhas.
 */
@Service
public class MogiAreaService {

    private final double[][] anel;

    public MogiAreaService() {
        this.anel = carregarAnel();
    }

    MogiAreaService(double[][] anel) {
        this.anel = anel;
    }

    public boolean dentroDeMogi(double latitude, double longitude) {
        boolean dentro = false;
        for (int i = 0, j = anel.length - 1; i < anel.length; j = i++) {
            double latI = anel[i][0];
            double lngI = anel[i][1];
            double latJ = anel[j][0];
            double lngJ = anel[j][1];
            boolean cruza = (lngI > longitude) != (lngJ > longitude)
                    && latitude < (latJ - latI) * (longitude - lngI) / (lngJ - lngI) + latI;
            if (cruza) {
                dentro = !dentro;
            }
        }
        return dentro;
    }

    private static double[][] carregarAnel() {
        try (InputStream entrada = new ClassPathResource("static/geo/mogi-das-cruzes.geojson").getInputStream()) {
            String texto = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            Matcher pares = Pattern.compile("\\[(-?\\d+(?:\\.\\d+)?),\\s*(-?\\d+(?:\\.\\d+)?)\\]").matcher(texto);
            List<double[]> pontos = new ArrayList<>();
            while (pares.find()) {
                double longitude = Double.parseDouble(pares.group(1));
                double latitude = Double.parseDouble(pares.group(2));
                pontos.add(new double[]{latitude, longitude});
            }
            if (pontos.size() < 3) {
                throw new IllegalStateException("Limite de Mogi das Cruzes sem pontos suficientes");
            }
            return pontos.toArray(double[][]::new);
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível carregar o limite de Mogi das Cruzes", e);
        }
    }
}
