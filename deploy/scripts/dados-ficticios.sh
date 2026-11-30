#!/usr/bin/env bash
# Cadastra dados FICTICIOS e demonstra a regra de negocio (409). Uso: bash dados-ficticios.sh http://URL_OU_IP
set -uo pipefail
BASE="${1:-http://127.0.0.1}"
H='Content-Type: application/json'
getid() { grep -o '"id":[0-9]*' | head -1 | cut -d: -f2; }
SFX="$(date +%s)"

echo "== 1) Plano";     P=$(curl -s -X POST "$BASE/api/planos" -H "$H" -d '{"nome":"Plano Mensal","descricao":"Acesso livre a musculacao","valor":99.90,"duracaoMeses":1,"ativo":true}' | getid)
echo "== 2) Professor"; F=$(curl -s -X POST "$BASE/api/professores" -H "$H" -d "{\"nome\":\"Professor Teste\",\"email\":\"prof.$SFX@example.com\",\"telefone\":\"45999990000\",\"especialidade\":\"Musculacao\",\"salario\":3000.00}" | getid)
echo "== 3) Aluno";     A=$(curl -s -X POST "$BASE/api/alunos" -H "$H" -d "{\"nome\":\"Aluno Teste\",\"email\":\"aluno.$SFX@example.com\",\"telefone\":\"45988880000\",\"dataNascimento\":\"2000-01-15\"}" | getid)
echo "plano=$P professor=$F aluno=$A"
echo "== 4) Matricula (esperado: 201)"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X POST "$BASE/api/matriculas" -H "$H" -d "{\"alunoId\":$A,\"planoId\":$P,\"professorId\":$F,\"dataInicio\":\"2026-12-01\",\"dataFim\":\"2027-01-01\",\"ativa\":true}"
echo "== 5) Segunda matricula ativa do mesmo aluno (esperado: 409 - regra de negocio)"
curl -s -w "\nHTTP %{http_code}\n" -X POST "$BASE/api/matriculas" -H "$H" -d "{\"alunoId\":$A,\"planoId\":$P,\"professorId\":$F,\"dataInicio\":\"2026-12-01\",\"dataFim\":\"2027-01-01\",\"ativa\":true}"
echo "== 6) Rota inexistente (esperado: 404)"
curl -s -o /dev/null -w "HTTP %{http_code}\n" "$BASE/api/rota-que-nao-existe"
