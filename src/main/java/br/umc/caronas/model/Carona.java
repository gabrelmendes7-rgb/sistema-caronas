package br.umc.caronas.model;

import br.umc.caronas.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

@Entity
@Table(name = "carona")
@Check(name = "chk_carona_vagas",
        constraints = "vagas_totais between 1 and 6 and vagas_disponiveis between 0 and vagas_totais")
public class Carona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SentidoCarona sentido;

    @Column(name = "latitude_partida", nullable = false)
    private double latitudePartida;

    @Column(name = "longitude_partida", nullable = false)
    private double longitudePartida;

    @Column(nullable = false, length = 150)
    private String destino;

    @Column(name = "data_hora_saida", nullable = false)
    private LocalDateTime dataHoraSaida;

    @Column(name = "vagas_totais", nullable = false)
    private int vagasTotais;

    @Column(name = "vagas_disponiveis", nullable = false)
    private int vagasDisponiveis;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_carona", nullable = false, length = 20)
    private StatusCarona statusCarona = StatusCarona.CRIADA;

    // Controle de concorrência otimista: duas aceitações simultâneas não ocupam a mesma vaga.
    @Version
    @Column(nullable = false)
    private int versao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "motorista_id", nullable = false)
    private Usuario motorista;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    /** Regra 5: ao aceitar uma reserva, decrementa; nunca fica negativa. */
    public void ocuparVaga() {
        if (vagasDisponiveis <= 0) {
            throw new RegraNegocioException("Não há vagas disponíveis nesta carona");
        }
        vagasDisponiveis--;
    }

    /** Regra 5: ao cancelar uma reserva aceita, incrementa; nunca passa do total. */
    public void liberarVaga() {
        if (vagasDisponiveis >= vagasTotais) {
            throw new RegraNegocioException("A carona já está com todas as vagas livres");
        }
        vagasDisponiveis++;
    }

    public boolean estaAberta() {
        return statusCarona == StatusCarona.CRIADA;
    }

    public boolean jaSaiu() {
        return !dataHoraSaida.isAfter(LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SentidoCarona getSentido() {
        return sentido;
    }

    public void setSentido(SentidoCarona sentido) {
        this.sentido = sentido;
    }

    public double getLatitudePartida() {
        return latitudePartida;
    }

    public void setLatitudePartida(double latitudePartida) {
        this.latitudePartida = latitudePartida;
    }

    public double getLongitudePartida() {
        return longitudePartida;
    }

    public void setLongitudePartida(double longitudePartida) {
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

    public int getVagasTotais() {
        return vagasTotais;
    }

    public void setVagasTotais(int vagasTotais) {
        this.vagasTotais = vagasTotais;
    }

    public int getVagasDisponiveis() {
        return vagasDisponiveis;
    }

    public void setVagasDisponiveis(int vagasDisponiveis) {
        this.vagasDisponiveis = vagasDisponiveis;
    }

    public StatusCarona getStatusCarona() {
        return statusCarona;
    }

    public void setStatusCarona(StatusCarona statusCarona) {
        this.statusCarona = statusCarona;
    }

    public int getVersao() {
        return versao;
    }

    public void setVersao(int versao) {
        this.versao = versao;
    }

    public Usuario getMotorista() {
        return motorista;
    }

    public void setMotorista(Usuario motorista) {
        this.motorista = motorista;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }
}
