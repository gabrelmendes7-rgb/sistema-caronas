-- Sistema de Caronas UMC - script de criacao do banco (MySQL 8.0.16+)
-- Opcional: a aplicacao cria as tabelas automaticamente (spring.jpa.hibernate.ddl-auto=update).

CREATE DATABASE IF NOT EXISTS caronas_umc
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE caronas_umc;

CREATE TABLE IF NOT EXISTS usuario (
  id         BIGINT       AUTO_INCREMENT PRIMARY KEY,
  nome       VARCHAR(100) NOT NULL,
  email      VARCHAR(120) NOT NULL UNIQUE,
  senha      VARCHAR(100) NOT NULL,           -- hash BCrypt, nunca a senha em texto puro
  cpf        CHAR(11)     NOT NULL UNIQUE,
  ra         VARCHAR(12)  NOT NULL UNIQUE,    -- registro academico (matricula) da UMC
  curso      VARCHAR(100) NOT NULL,
  avaliacao  DOUBLE       NOT NULL DEFAULT 5.0,
  perfil     VARCHAR(20)  NOT NULL DEFAULT 'USUARIO'
);

CREATE TABLE IF NOT EXISTS veiculo (
  id              BIGINT      AUTO_INCREMENT PRIMARY KEY,
  modelo          VARCHAR(60) NOT NULL,
  cor             VARCHAR(30) NOT NULL,
  placa           CHAR(7)     NOT NULL UNIQUE,
  proprietario_id BIGINT      NOT NULL,
  CONSTRAINT fk_veiculo_proprietario FOREIGN KEY (proprietario_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS carona (
  id                BIGINT       AUTO_INCREMENT PRIMARY KEY,
  sentido           VARCHAR(20)  NOT NULL,    -- PARA_UMC ou SAINDO_DA_UMC
  latitude_partida  DOUBLE       NOT NULL,
  longitude_partida DOUBLE       NOT NULL,
  destino           VARCHAR(150) NOT NULL,
  data_hora_saida   DATETIME     NOT NULL,
  vagas_totais      INT          NOT NULL,
  vagas_disponiveis INT          NOT NULL,
  status_carona     VARCHAR(20)  NOT NULL,
  versao            INT          NOT NULL DEFAULT 0,
  motorista_id      BIGINT       NOT NULL,
  veiculo_id        BIGINT       NOT NULL,
  CONSTRAINT fk_carona_motorista FOREIGN KEY (motorista_id) REFERENCES usuario (id),
  CONSTRAINT fk_carona_veiculo   FOREIGN KEY (veiculo_id)   REFERENCES veiculo (id),
  CONSTRAINT chk_carona_vagas CHECK (
    vagas_totais BETWEEN 1 AND 6
    AND vagas_disponiveis BETWEEN 0 AND vagas_totais
  )
);

CREATE TABLE IF NOT EXISTS reserva (
  id               BIGINT      AUTO_INCREMENT PRIMARY KEY,
  data_solicitacao DATETIME    NOT NULL,
  status_reserva   VARCHAR(20) NOT NULL,
  passageiro_id    BIGINT      NOT NULL,
  carona_id        BIGINT      NOT NULL,
  nota_motorista   INT         NULL,
  CONSTRAINT fk_reserva_passageiro FOREIGN KEY (passageiro_id) REFERENCES usuario (id),
  CONSTRAINT fk_reserva_carona     FOREIGN KEY (carona_id)     REFERENCES carona (id),
  INDEX idx_reserva_carona_passageiro (carona_id, passageiro_id)
);
