package br.umc.caronas.dto;

import br.umc.caronas.model.SentidoCarona;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class CaronaForm {

    @NotNull(message = "Informe se a carona vai para a UMC ou sai da UMC")
    private SentidoCarona sentido;

    @NotNull(message = "Informe a latitude da partida")
    @DecimalMin(value = "-90.0", message = "Latitude deve estar entre -90 e 90")
    @DecimalMax(value = "90.0", message = "Latitude deve estar entre -90 e 90")
    private Double latitudePartida;

    @NotNull(message = "Informe a longitude da partida")
    @DecimalMin(value = "-180.0", message = "Longitude deve estar entre -180 e 180")
    @DecimalMax(value = "180.0", message = "Longitude deve estar entre -180 e 180")
    private Double longitudePartida;

    // Obrigatório apenas quando a carona sai da UMC (conferido no service).
    @Size(max = 150, message = "O destino deve ter no máximo 150 caracteres")
    private String destino;

    @NotNull(message = "Informe a data e a hora da saída")
    @Future(message = "A saída deve ser em uma data futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dataHoraSaida;

    @NotNull(message = "Informe o número de vagas")
    @Min(value = 1, message = "A carona deve ter pelo menos 1 vaga")
    @Max(value = 6, message = "A carona pode ter no máximo 6 vagas")
    private Integer vagasTotais;

    @NotNull(message = "Escolha um veículo")
    private Long veiculoId;

    public SentidoCarona getSentido() {
        return sentido;
    }

    public void setSentido(SentidoCarona sentido) {
        this.sentido = sentido;
    }

    public Double getLatitudePartida() {
        return latitudePartida;
    }

    public void setLatitudePartida(Double latitudePartida) {
        this.latitudePartida = latitudePartida;
    }

    public Double getLongitudePartida() {
        return longitudePartida;
    }

    public void setLongitudePartida(Double longitudePartida) {
        this.longitudePartida = longitudePartida;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public LocalDateTime getDataHoraSaida() {
        return dataHoraSaida;
    }

    public void setDataHoraSaida(LocalDateTime dataHoraSaida) {
        this.dataHoraSaida = dataHoraSaida;
    }

    public Integer getVagasTotais() {
        return vagasTotais;
    }

    public void setVagasTotais(Integer vagasTotais) {
        this.vagasTotais = vagasTotais;
    }

    public Long getVeiculoId() {
        return veiculoId;
    }

    public void setVeiculoId(Long veiculoId) {
        this.veiculoId = veiculoId;
    }

    @AssertTrue(message = "A saída não pode ser mais de 15 dias no futuro")
    public boolean isDataHoraDentroDoLimite() {
        if (dataHoraSaida == null) {
            return true;
        }
        return !dataHoraSaida.isAfter(LocalDateTime.now().plusDays(15));
    }
}
