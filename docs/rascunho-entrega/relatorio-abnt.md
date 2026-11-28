# Sistema de Caronas UMC — Relatório (estrutura ABNT)

> Documento-base para o trabalho acadêmico. Exportar para Word e aplicar normas ABNT NBR 14724
> (margens, fonte Times 12, espaçamento 1,5, sumário automático).

## Folha de rosto

Universidade de Mogi das Cruzes (UMC)  
Curso: _[preencher]_  
Disciplina: _[preencher]_  
Título: **Sistema de Caronas UMC — compartilhamento de transporte entre estudantes**  
Autores: Bruno Hoogeboom Pinheiro; Gabriel Mendes da Silva; Anderson Rodriguez do Nascimento;
Rebeca de Souza Barossi; Ryan Mello Oliveira da Silva  
Local e ano: Mogi das Cruzes, 2025

## Resumo

O trabalho apresenta uma aplicação web para oferta e reserva de caronas entre estudantes da UMC,
garantindo que o campus seja origem ou destino da viagem. São descritas as regras de negócio
(partida em Mogi, raio do campus, limite de agendamento, controle de vagas), a arquitetura
Spring Boot com Thymeleaf e MySQL, e as validações automáticas por testes unitários.

**Palavras-chave:** carona; transporte universitário; Spring Boot; Thymeleaf; geolocalização.

## 1 Introdução

Mobilidade entre casa e campus é um problema recorrente para estudantes. O sistema proposto
centraliza ofertas e pedidos de carona, com regras que respeitam o contexto local (Mogi das Cruzes e campus UMC).

## 2 Objetivo

Desenvolver um MVP web seguro e utilizável para cadastro, oferta, busca, reserva e avaliação
de caronas vinculadas à UMC, com prazo de entrega acadêmico definido pela equipe.

## 3 Referencial teórico e tecnologias

- Java 21, Spring Boot 4, Spring Security, Spring Data JPA  
- Thymeleaf (interface server-side)  
- MySQL 8  
- Leaflet / OpenStreetMap (mapa de partida)  
- BCrypt para senhas

## 4 Metodologia e divisão do trabalho

Desenvolvimento incremental em repositório Git com integração contínua manual (`mvn test`).
Divisão conforme [INTEGRANTES.md](../INTEGRANTES.md): Gabriel (base e segurança), Anderson (regras de carona/reserva),
Rebeca (telas de usuário), Ryan (painel, mapa, fluxo de reservas), Bruno (documentação e apresentação).

## 5 Requisitos e regras de negócio

1. Carona **indo para a UMC**: partida dentro do contorno de Mogi das Cruzes (malha do IBGE); destino = campus.  
2. Carona **saindo da UMC**: partida dentro de 400 m do campus; destino informado em texto.  
3. Agendamento de saída: futuro, máximo 15 dias.  
4. Iniciar viagem só após o horário de saída cadastrado.  
5. Reservas com aceite/recusa; vagas controladas com otimismo (`versao`).  
6. Após **concluir** a carona, passageiro com reserva aceita avalia o motorista (1–5); média atualizada.  
7. **Sem** recuperação automática de senha no MVP (suporte manual / admin).

## 6 Implementação

Descrição das camadas: controllers Thymeleaf, services com regras, entidades JPA, testes Mockito.
Configurações: `app.campus.*`, `app.mogi.*`, credenciais em `.env`.

## 7 Testes

`.\mvnw.cmd test` — serviços de carona, reserva, campus, área de Mogi e validadores, sem dependência de MySQL.

## 8 Limitações

- O contorno de Mogi das Cruzes usa a malha do IBGE simplificada. Distritos rurais do município continuam dentro.  
- Destino na volta da UMC não é geocodificado.  
- Sem aplicativo mobile nativo; sem integração de e-mail/SMS.  
- Sem planejamento de trajeto com paradas intermediárias.

## 9 Conclusão

O MVP atende o fluxo principal da disciplina: autenticação, oferta, mapa por sentido, reserva,
controle de horário, avaliação pós-viagem e documentação para apresentação.

## Referências

SPRING. Spring Boot Reference Documentation. Disponível em: https://spring.io/projects/spring-boot.  
MYSQL. MySQL 8.0 Reference Manual.  
LEAFLET. Leaflet — an open-source JavaScript library for mobile-friendly interactive maps.

