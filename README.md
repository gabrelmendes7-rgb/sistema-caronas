# Sistema de Caronas UMC

Aplicação web para estudantes da Universidade de Mogi das Cruzes (UMC) oferecerem e reservarem caronas
com origem ou destino no campus.

**Stack:** Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Thymeleaf, MySQL 8 e Maven (wrapper incluso).

Integrantes: veja [INTEGRANTES.md](INTEGRANTES.md).

## Pré-requisitos

- JDK 21 ou superior
- MySQL 8.0.16 ou superior em execução
- Não é necessário instalar o Maven: use `mvnw` / `mvnw.cmd`

## Como rodar

1. Copie `.env.example` para `.env` e preencha usuário e senha do seu MySQL:

   ```powershell
   Copy-Item .env.example .env
   ```

2. (Opcional) Crie o banco manualmente com `database/schema.sql`. Se não fizer isso, a aplicação cria o banco
   `caronas_umc` e as tabelas automaticamente na primeira execução.

3. Suba a aplicação:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Acesse <http://localhost:8080>.

## O que já funciona

- Cadastro em `/cadastro`. A senha é gravada com hash BCrypt, nunca em texto puro.
- Login em `/login`. O campo de usuário é o e-mail.
- Perfil, veículos e troca de senha exigem login.
- `/admin/usuarios` só abre para o perfil `ADMIN`. Um usuário comum vê "Acesso negado".

### Caronas e reservas

- `/caronas`: busca por destino (só caronas abertas e com saída futura). `/caronas/nova`: oferecer carona.
- `/caronas/minhas`: caronas que eu ofereço. `/caronas/{id}`: detalhe, com as solicitações para o motorista.
- `/reservas/minhas`: caronas que eu pedi. O motorista aceita ou recusa na tela da carona.
- A carona precisa ter a UMC como origem ou destino. Saindo da UMC, a partida deve estar a até 1 km do campus
  (`app.campus.*` em `application.properties`).
- `vagasDisponiveis` fica entre 0 e `vagasTotais`: aceitar uma reserva decrementa, cancelar uma reserva aceita
  incrementa. O banco também confere isso (`CHECK`) e a coluna `versao` evita duas aceitações simultâneas.
- Testes das regras: `.\mvnw.cmd test` (não precisam de banco).

Para promover um administrador, entre no MySQL e rode (depois faça login de novo):

```sql
USE caronas_umc;
UPDATE usuario SET perfil = 'ADMIN' WHERE email = 'seu-email@exemplo.com';
```

## Configurações sensíveis

A senha do banco **não está no código**. O `application.properties` lê `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`
de variáveis de ambiente ou do arquivo `.env` (que está no `.gitignore`).
