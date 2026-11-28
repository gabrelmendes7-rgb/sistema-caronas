# Roteiro de apresentação (10–15 min)

## 0. Abertura (1 min)

- Nome do sistema: **UMC Carona**  
- Problema: estudantes precisam de carona com origem/destino no campus.  
- Stack em uma frase: Spring Boot + Thymeleaf + MySQL + mapa Leaflet.

## 1. Equipe (30 s)

Mostrar slide ou [INTEGRANTES.md](../INTEGRANTES.md).

## 2. Demo — contas sugeridas

Preparar antes: 2 usuários (motorista e passageiro), 1 veículo cadastrado, XAMPP/MySQL e `.env` OK.

### Passo A — Login e painel (1 min)

1. Login do **motorista**.  
2. `/painel` — resumo e atalhos.

### Passo B — Ofertar carona indo à UMC (2 min)

1. `/caronas/nova`, sentido **Indo para a UMC**.  
2. Mostrar mapa **sem** círculo do campus; marcar partida em Mogi.  
3. Agendar saída (hoje ou amanhã, &lt;= 15 dias). Publicar.

### Passo C — Ofertar saindo da UMC (1 min)

1. Novo form, sentido **Saindo da UMC** — círculo de 400 m, destino texto (ex. Centro).

### Passo D — Passageiro reserva (1 min)

1. Login do **passageiro**.  
2. `/caronas`, buscar, abrir detalhe, **Solicitar vaga**.

### Passo E — Motorista aceita (1 min)

1. Voltar ao motorista, detalhe da carona, **Aceitar** solicitação.

### Passo F — Horário e iniciar (1–2 min)

1. Explicar que **Iniciar** só aparece após o horário de saída (ou adiantar relógio / carona com horário passado em ambiente de teste).  
2. **Iniciar** → **Concluir** carona.

### Passo G — Avaliação (1 min)

1. Passageiro: detalhe da carona ou `/reservas/minhas`, nota 1–5.  
2. Mostrar média do motorista atualizada no detalhe.

## 3. Regras que importam (2 min)

- Partida em Mogi (indo à UMC) vs campus (saindo).  
- 15 dias, vagas, sem auto “esqueci senha” (recuperação pela equipe se alguém perguntar).

## 4. Qualidade e encerramento (1 min)

- `mvn test` no CI local.  
- Repositório GitHub privado do grupo.  
- Próximos passos **fora** do MVP: app mobile, e-mail, rotas com paradas (não fazem parte desta entrega).

## Checklist antes de apresentar

- [ ] MySQL ligado, app na porta 8080  
- [ ] Dados de demo sem dados pessoais reais  
- [ ] Uma carona já com horário passado para demo de “iniciar”  
- [ ] Slides com print do mapa nos dois sentidos
