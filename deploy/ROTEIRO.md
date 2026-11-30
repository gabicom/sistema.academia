# Roteiro de execução — Academia (PROEX) na AWS EC2

Ordem sugerida, já mapeada para os requisitos R01–R14 do PDF. Tudo que está em **[PRINT]** é evidência
que precisa entrar no relatório (com legenda: objetivo, comando/ação, resultado, interpretação).

## 0. Antes de tudo (no seu computador)
1. Suba esta pasta para um repositório **privado** no GitHub (o `.gitignore` já bloqueia `target/`, `*.pem`, `*.env`).
   Anote a URL e o commit (`git rev-parse --short HEAD`). → R01 / R06
2. Rode o projeto localmente uma vez (PostgreSQL local + variável `DB_PASSWORD`) para confirmar que funciona.
3. Combine o responsável pela conta AWS (e-mail institucional FAG). Ninguém compartilha senha nem `.pem`.

## 1. Conta AWS e Free Plan (R02)
- Cadastro em https://aws.amazon.com/pt/free/ com o e-mail da FAG, mantendo **Free Plan**.
- **[PRINT]** painel *Free plan status* (saldo e dias restantes) — ocultar nome, e-mail e IDs de faturamento.
- Preencher a tabela de recursos (região, tipo de instância, disco) **antes** de criar a EC2.
- Repetir o print do saldo: após criar a EC2, após o deploy e antes da apresentação.

## 2. Criar a EC2 (R03, R04)
- Nome: `proex-academia-grupoXX`. AMI: **Ubuntu Server 24.04 LTS**. Disco gp3 de 12–16 GB.
- Tipo: use um tipo marcado como **elegível ao Free Plan** no console. Spring Boot + PostgreSQL pedem
  ~1 GB+ de RAM: prefira 2 GB de RAM (ex.: classe `t3.small`, se elegível); com 1 GB o `01-preparar-so.sh` cria swap
  e o serviço já limita a JVM (`-Xmx384m`), mas fica apertado.
- Par de chaves: criar `.pem`, guardar fora de repositórios/chats.
- Security Group (entrada): **22** só `SEU_IP/32`; **80** `0.0.0.0/0`; **443** `0.0.0.0/0` (quando houver HTTPS).
  **Não abrir 8080 nem 5432.**
- **[PRINT]** tela do Summary, instância `running` com 2/2 checks, regras de entrada do Security Group.

## 3. Acesso e sistema (R03, R05)
```bash
chmod 400 ~/chaves/proex.pem
ssh -i ~/chaves/proex.pem ubuntu@IP_PUBLICO
hostnamectl; uname -a; free -h; df -h        # [PRINT] + interpretar cada saída
```
Usuário individual por integrante (sem compartilhar chave privada), conforme seção 7.4 do PDF:
```bash
sudo adduser colega1                          # repita por integrante
# o integrante gera ssh-keygen -t ed25519 no PC dele e você cola só a chave PÚBLICA:
sudo mkdir -p /home/colega1/.ssh && sudo nano /home/colega1/.ssh/authorized_keys
sudo chown -R colega1:colega1 /home/colega1/.ssh && sudo chmod 700 /home/colega1/.ssh && sudo chmod 600 /home/colega1/.ssh/authorized_keys
# só se o integrante precisar administrar:  sudo usermod -aG sudo colega1
```
Testar o login do colega em **outro terminal** antes de qualquer mudança de política. Confirmar root remoto desligado:
`sudo grep -r PermitRootLogin /etc/ssh/` (padrão do Ubuntu: `prohibit-password`; se quiser, defina `PermitRootLogin no`).

## 4. Implantação (R06, R07, R08)
```bash
git clone https://github.com/SEU_USUARIO/academia.git ~/academia   # repo privado: usar deploy key/token (não colar token no relatório)
cd ~/academia
bash deploy/scripts/01-preparar-so.sh
bash deploy/scripts/02-banco.sh          # gera senha aleatória em /etc/academia/academia.env
bash deploy/scripts/03-build-e-deploy.sh # build Maven + serviço systemd
bash deploy/scripts/04-nginx.sh          # conf própria + nginx -t + reload
```
- Teste externo (celular em 4G): `http://IP_PUBLICO/` → painel Fitness Academy.
- **[PRINT]** `sudo nginx -t`, `systemctl is-enabled nginx academia`, `systemctl status nginx academia`, conteúdo de
  `/etc/nginx/sites-available/academia` e `/etc/systemd/system/academia.service`.
- Dados fictícios + 2ª funcionalidade (R01): `bash deploy/scripts/dados-ficticios.sh http://IP_PUBLICO`
  (cria plano/professor/aluno/matrícula; a 2ª matrícula ativa do mesmo aluno retorna **409**).
  Depois recarregue o painel: os contadores deixam de ser 0. **[PRINT]**
- **Reboot controlado (R08):** `sudo reboot` → reconectar → `systemctl is-active nginx postgresql academia` e abrir a URL
  sem iniciar nada manualmente. Anotar horário e resultado. **[PRINT]**
  (o app leva ~30–60 s para subir depois do boot.)

## 5. Segurança e HTTPS (R09)
- `sudo apt update && sudo apt upgrade -y`; **[PRINT]** `apt list --upgradable`.
- `sudo ss -lntp` → deve mostrar 22 e 80 em `0.0.0.0`, e 8080 / 5432 só em `127.0.0.1`. **[PRINT]**
- `ls -l /etc/academia` → `-rw-r----- root academia`. Explique no relatório por que o `.env` não está no Git.
- UFW é opcional (liberar 22 **antes** de ativar): `sudo ufw allow 22/tcp && sudo ufw allow 80/tcp && sudo ufw allow 443/tcp && sudo ufw enable`.
- HTTPS: precisa de um nome DNS que o grupo controle (ex.: subdomínio gratuito legítimo). Com o DNS apontando para o IP:
  troque `server_name _;` pelo nome no arquivo do Nginx, `sudo nginx -t && sudo systemctl reload nginx`, depois
  `sudo certbot --nginx` e `sudo certbot renew --dry-run` (instalação do Certbot via snap, conforme [A15] do PDF).
  Se não for possível, documente as tentativas e o motivo (vale 1 pt) — e **não** envie dados reais por HTTP.
- Atenção: **stop/start** da instância muda o IP público (reboot não). Se usar DNS, atualizar o registro.

## 6. Logs e monitoramento (R10)
```bash
uptime; free -h; df -h; ps aux --sort=-%mem | head
curl -i http://IP_PUBLICO/api/planos          # requisição normal  -> 200
curl -i http://IP_PUBLICO/api/rota-inexistente # rota inexistente   -> 404
sudo tail -n 20 /var/log/nginx/access.log     # localizar as duas linhas pelo horário/URL
sudo journalctl -u academia -n 30 --no-pager
```
Interpretar pelo menos uma mensagem (ex.: linha do access.log com `404`). Atalho: `bash deploy/scripts/coletar-evidencias.sh`.

## 7. Teste de concorrência (R13)
No PC: `bash deploy/scripts/teste-concorrencia.sh http://IP_PUBLICO` (ou `.\teste-concorrencia.ps1 -Url http://IP_PUBLICO` no PowerShell).
5 requisições simultâneas; comparar com `access.log`. Possível gargalo para comentar: JVM com heap de 384 MB, 1–2 vCPU,
pool de conexões com o PostgreSQL (Hikari, padrão 10) e uma única instância sem balanceador.

## 8. Backup e restauração (R12)
```bash
sudo bash ~/academia/deploy/scripts/backup.sh
# no PC do integrante (copiar para FORA da EC2):
scp -i ~/chaves/proex.pem 'ubuntu@IP_PUBLICO:/var/backups/academia/*' ./backup/
sudo bash ~/academia/deploy/scripts/teste-restauracao.sh     # restaura em banco de teste e compara contagens
```
Teste de restauração de configuração: `sudo cp /etc/nginx/sites-available/academia /tmp/academia.bak`, restaure a partir do
`config-*.tar.gz` extraído em `/tmp`, `sudo nginx -t`, recarregue e valide. O dump só contém dados **fictícios**.
O arquivo de segredos **não** entra no backup (recriar com `02-banco.sh` ou guardar cifrado à parte).

## 9. Incidente controlado (R11) — executar manualmente, comando a comando
```bash
curl -s -o /dev/null -w "ANTES  HTTP %{http_code}\n" http://IP_PUBLICO/api/planos     # 200
systemctl is-active academia
sudo systemctl stop academia                                                              # falha introduzida
curl -s -o /dev/null -w "FALHA  HTTP %{http_code}\n" http://IP_PUBLICO/api/planos     # 502
sudo systemctl status academia --no-pager | head
sudo tail -n 5 /var/log/nginx/error.log      # "connect() failed ... 127.0.0.1:8080 ... Connection refused"
sudo systemctl start academia                                                             # recuperação (aguardar ~30-60 s)
curl -s -o /dev/null -w "DEPOIS HTTP %{http_code}\n" http://IP_PUBLICO/api/planos     # 200
```
Explicar: o Nginx está ativo, mas o upstream (Spring Boot) está parado → **502**, não 404.

## 10. Encerramento consciente (R14)
Antes de encerrar: backup externo feito, repositório atualizado, prints do saldo. **Stop** ≠ **Terminate**:
terminar apaga o volume raiz. Depois da nota, terminar a instância, liberar IP elástico (se criou), apagar volumes e
snapshots órfãos e conferir o painel de billing. Registrar o procedimento no relatório.
