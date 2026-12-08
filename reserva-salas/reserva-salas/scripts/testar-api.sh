#!/usr/bin/env bash
# Testa todas as rotas e erros do enunciado. Uso: ./scripts/testar-api.sh  (com a API rodando e o banco vazio)
URL=${URL:-http://localhost:8080}
AUTH="avaliador:senai123"
PASS=0; FAIL=0

t() { # t "descrição" status_esperado metodo caminho [json] [auth]
  local desc=$1 esp=$2 met=$3 cam=$4 json=$5 aut=${6:-$AUTH}
  local args=(-s -o /tmp/resp.json -w "%{http_code}" -X "$met" "$URL$cam")
  [ "$aut" != "-" ] && args+=(-u "$aut")
  [ -n "$json" ] && args+=(-H "Content-Type: application/json" -d "$json")
  local cod; cod=$(curl "${args[@]}")
  if [ "$cod" = "$esp" ]; then PASS=$((PASS+1)); echo "OK   $cod $met $cam  ($desc)";
  else FAIL=$((FAIL+1)); echo "FALHA esperado $esp veio $cod $met $cam ($desc)"; fi
  echo "     $(head -c 300 /tmp/resp.json)"
}
R() { # monta JSON de reserva: participantes inicio fim salaId
  echo "{\"responsavel\":\"Maria da Silva\",\"emailResponsavel\":\"maria.silva@email.com\",\"quantidadeParticipantes\":$1,\"dataHoraInicio\":\"2026-12-10T$2:00\",\"dataHoraFim\":\"2026-12-10T$3:00\",\"finalidade\":\"Reunião de planejamento\",\"salaId\":$4}"
}

echo "== Segurança =="
t "status é público"              200 GET /status "" -
t "sem credencial"                401 GET /salas "" -
t "senha errada"                  401 GET /salas "" "avaliador:errada"

echo "== Salas =="
t "lista vazia"                   200 GET /salas
t "cadastrar sala 1"              201 POST /salas '{"nome":"Sala de Reuniões 1","localizacao":"Bloco A - Segundo andar","capacidade":12,"ativa":true}'
t "cadastrar sala 2"              201 POST /salas '{"nome":"Auditório Principal","localizacao":"Bloco B - Térreo","capacidade":80,"ativa":true}'
t "cadastrar sala 3 inativa"      201 POST /salas '{"nome":"Laboratório de Informática","localizacao":"Bloco C","capacidade":30,"ativa":false}'
t "sala sem nome / capacidade 0"  400 POST /salas '{"nome":"","localizacao":"X","capacidade":0,"ativa":true}'
t "JSON malformado"               400 POST /salas '{"nome": '
t "listar salas"                  200 GET /salas
t "buscar sala 1"                 200 GET /salas/1
t "sala inexistente"              404 GET /salas/999
t "id não numérico"               400 GET /salas/abc

echo "== Reservas: cadastro =="
t "reserva válida 14-16"          201 POST /reservas "$(R 10 14:00 16:00 1)"
t "conflito 13-15"                409 POST /reservas "$(R 5 13:00 15:00 1)"
t "conflito 14:30-15:30"          409 POST /reservas "$(R 5 14:30 15:30 1)"
t "conflito 15-17"                409 POST /reservas "$(R 5 15:00 17:00 1)"
t "conflito 14-16"                409 POST /reservas "$(R 5 14:00 16:00 1)"
t "sem conflito 12-14"            201 POST /reservas "$(R 5 12:00 14:00 1)"
t "sem conflito 16-18"            201 POST /reservas "$(R 5 16:00 18:00 1)"
t "mesmo horário em outra sala"   201 POST /reservas "$(R 5 14:00 16:00 2)"
t "capacidade excedida"           422 POST /reservas "$(R 13 08:00 09:00 1)"
t "sala inativa"                  422 POST /reservas "$(R 5 08:00 09:00 3)"
t "sala inexistente"              404 POST /reservas "$(R 5 08:00 09:00 999)"
t "início depois do fim"          400 POST /reservas "$(R 5 10:00 09:00 1)"
t "início igual ao fim"           400 POST /reservas "$(R 5 10:00 10:00 1)"
t "e-mail inválido e campos vazios" 400 POST /reservas '{"responsavel":"","emailResponsavel":"naoeemail","quantidadeParticipantes":0,"finalidade":""}'
t "data em formato errado"        400 POST /reservas '{"responsavel":"A","emailResponsavel":"a@a.com","quantidadeParticipantes":1,"dataHoraInicio":"10/12/2026","dataHoraFim":"2026-12-10T10:00:00","finalidade":"x","salaId":1}'

echo "== Reservas: consultas =="
t "listar todas"                  200 GET /reservas
t "filtro salaId=1"               200 GET "/reservas?salaId=1"
t "filtro status=AGENDADA"        200 GET "/reservas?status=AGENDADA"
t "filtro salaId=1&status=CANCELADA (vazio)" 200 GET "/reservas?salaId=1&status=CANCELADA"
t "filtro sala inexistente (vazio)" 200 GET "/reservas?salaId=999"
t "status inválido"               400 GET "/reservas?status=XYZ"
t "buscar reserva 1"              200 GET /reservas/1
t "reserva inexistente"           404 GET /reservas/999

echo "== Reservas: atualização =="
t "atualizar a própria reserva no mesmo horário (não conflita consigo)" 200 PUT /reservas/1 "$(R 8 14:00 16:00 1)"
t "atualizar p/ sala 2, 15-17 (conflita com a reserva 4)" 409 PUT /reservas/1 "$(R 8 15:00 17:00 2)"
t "atualizar p/ sala 2, 16-18 (livre)" 200 PUT /reservas/1 "$(R 8 16:00 18:00 2)"
t "atualizar reserva inexistente" 404 PUT /reservas/999 "$(R 8 15:00 17:00 2)"
t "atualizar com sala inexistente" 404 PUT /reservas/1 "$(R 8 15:00 17:00 999)"
t "atualizar com sala inativa"    422 PUT /reservas/1 "$(R 8 15:00 17:00 3)"
t "atualizar com dados inválidos" 400 PUT /reservas/1 '{"responsavel":""}'

echo "== Cancelamento =="
t "cancelar reserva 2"            200 PATCH /reservas/2/cancelamento
t "cancelar de novo"              409 PATCH /reservas/2/cancelamento
t "cancelar inexistente"          404 PATCH /reservas/999/cancelamento
t "cancelada não bloqueia: 12-14 de novo" 201 POST /reservas "$(R 5 12:00 14:00 1)"
t "filtro status=CANCELADA"       200 GET "/reservas?status=CANCELADA"
t "cancelar sem credencial"       401 PATCH /reservas/3/cancelamento "" -

echo; echo "Resultado: $PASS OK, $FAIL falhas"
