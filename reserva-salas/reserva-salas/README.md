# API de Reservas de Salas (simulado)

Java 21 · Spring Boot 3.5 · Spring Data JPA · Spring Security (HTTP Basic) · Flyway · PostgreSQL

## Como rodar

1. Crie **só o banco vazio** no PostgreSQL (as tabelas quem cria é o Flyway):
   ```sql
   CREATE DATABASE reservas_salas;
   ```
2. Ajuste usuário/senha do banco em `src/main/resources/application.properties`
   (ou use as variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`). Padrão: `postgres` / `postgres`.
3. Rode:
   ```bash
   mvn spring-boot:run
   ```
   No log devem aparecer `Migrating schema "public" to version "1 ..."` e `"2 ..."`.
4. Teste: `GET http://localhost:8080/status` (sem login) → `{"status":"online"}`.

Usuário da API: **avaliador** / **senai123** (Basic Auth no Postman: aba *Authorization* → *Basic Auth*).

## Rotas

| Método | Rota | Sucesso | Erros possíveis |
|---|---|---|---|
| GET | `/status` (pública) | 200 | — |
| POST | `/salas` | 201 + `Location` | 400, 401 |
| GET | `/salas` | 200 (`[]` se vazio) | 401 |
| GET | `/salas/{id}` | 200 | 404, 400 (id não numérico), 401 |
| POST | `/reservas` | 201 + `Location` | 400, 404 (sala), 409 (conflito), 422 (sala inativa / capacidade), 401 |
| GET | `/reservas?salaId=&status=` | 200 (`[]` se vazio) | 400 (status inválido), 401 |
| GET | `/reservas/{id}` | 200 | 404, 401 |
| PUT | `/reservas/{id}` | 200 | 400, 404 (reserva ou sala), 409, 422, 401 |
| PATCH | `/reservas/{id}/cancelamento` | 200 | 404, 409 (já cancelada / concluída), 401 |

## Teste automático de todas as rotas

Com a API rodando e o banco vazio:
```bash
./scripts/testar-api.sh
```
São 49 chamadas cobrindo todos os casos do enunciado (resultado esperado: `49 OK, 0 falhas`).

## Estrutura

```
src/main/java/br/com/senai/reservasalas
├── config/        SecurityConfig (HTTP Basic, usuário, BCrypt)
├── controller/    StatusController, SalaController, ReservaController
├── dto/           Requests (entrada) e Responses (saída) como records
├── entity/        Sala, Reserva, StatusReserva (enum)
├── exception/     Exceções de negócio + GlobalExceptionHandler
├── repository/    SalaRepository, ReservaRepository (consulta de conflito)
└── service/       SalaService, ReservaService (regras de negócio)
src/main/resources
├── application.properties
└── db/migration/  V1__criar_tabela_salas.sql, V2__criar_tabela_reservas.sql
```

Veja o **GUIA.md** para a explicação de cada decisão e um roteiro para outros temas.
