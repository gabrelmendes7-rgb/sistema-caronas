# Sistema de Caronas UMC

Aplicação web para estudantes da Universidade de Mogi das Cruzes (UMC) oferecerem e reservarem caronas
com origem ou destino no campus.

**Stack:** Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Thymeleaf, MySQL 8 e Maven (wrapper incluso).

Integrantes: veja [INTEGRANTES.md](INTEGRANTES.md).

## Pré-requisitos

- JDK 21 ou superior
- MySQL 8 em execução (na sala, use o XAMPP)
- Não é necessário instalar o Maven: use `mvnw.cmd`

## Como rodar na sala (XAMPP)

O XAMPP já traz o usuário `root` com **senha vazia**. Não precisa criar usuário nem banco na mão.

1. Abra o **XAMPP Control Panel** e clique em **Start** só no **MySQL**. O Apache não é usado.
2. Na pasta do projeto, no PowerShell:

   ```powershell
   cd C:\Projetos\sistema-caronas
   Copy-Item .env.example .env
   .\mvnw.cmd spring-boot:run
   ```

3. Abra <http://localhost:8080>.

O arquivo `.env.example` já vem com `DB_USERNAME=root` e `DB_PASSWORD=` vazio. A aplicação também usa esses valores se o `.env` não existir. O banco `caronas_umc` é criado sozinho na primeira subida.

### Se aparecer "Access denied" ou "Communications link failure"

- **Access denied for user 'root'**: o MySQL dessa máquina tem senha. Abra o `.env` e coloque a senha depois do igual, sem aspas: `DB_PASSWORD=a-senha-daqui`. Salve e suba de novo.
- **Communications link failure**: o MySQL do XAMPP não está verde (Start).
- **Port 8080 already in use**: outro `spring-boot:run` ainda está aberto. Feche aquele terminal ou encerre o processo Java.

Não use o phpMyAdmin para criar usuário. Só ligue o MySQL e rode o comando acima.

## O que já funciona

- Cadastro em `/cadastro`. A senha é gravada com hash BCrypt, nunca em texto puro.
- Login em `/login`. O campo de usuário é o e-mail.
- Perfil, veículos e troca de senha exigem login.
- `/admin/usuarios` só abre para o perfil `ADMIN`. Um usuário comum vê "Acesso negado".

### Caronas e reservas

- `/caronas`: busca por destino (só caronas abertas e com saída futura). `/caronas/nova`: oferecer carona.
- `/caronas/minhas`: caronas que eu ofereço. `/caronas/{id}`: detalhe, com as solicitações para o motorista.
- `/reservas/minhas`: caronas que eu pedi. O motorista aceita ou recusa na tela da carona.
- A carona precisa ter a UMC como origem ou destino. Saindo da UMC, a partida deve estar a até 400 m do campus
  (`app.campus.raio-metros` em `application.properties`). Indo para a UMC, a partida precisa estar dentro do
  município de Mogi das Cruzes (malha do IBGE, não um retângulo). Suzano, Poá e Itaquaquecetuba ficam de fora.
- `vagasDisponiveis` fica entre 0 e `vagasTotais`: aceitar uma reserva decrementa, cancelar uma reserva aceita
  incrementa. O banco também confere isso (`CHECK`) e a coluna `versao` evita duas aceitações simultâneas.
- Testes das regras: `.\mvnw.cmd test` (não precisam de banco).

Para promover um administrador, entre no MySQL e rode (depois faça login de novo):

```sql
USE caronas_umc;
UPDATE usuario SET perfil = 'ADMIN' WHERE email = 'seu-email@exemplo.com';
```

## Configurações sensíveis

O `application.properties` lê `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` do arquivo `.env` (que está no `.gitignore`).
Se o `.env` não existir, vale o padrão do XAMPP: usuário `root` e senha vazia. Não commite senha real.
