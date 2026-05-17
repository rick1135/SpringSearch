# SpringSearch: Gupy Job Tracker

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-brightgreen?style=for-the-badge&logo=spring)
![Docker](https://img.shields.io/badge/Docker-Ready-blue?style=for-the-badge&logo=docker)
![Telegram API](https://img.shields.io/badge/Telegram-Bot-blue?style=for-the-badge&logo=telegram)

Bot em Java com Spring Boot que monitora vagas na Gupy e envia alertas formatados para um chat ou grupo do Telegram.

## Sobre o Projeto

Buscar vagas de emprego diariamente pode ser um processo repetitivo. O **SpringSearch** automatiza essa tarefa atuando como um radar de oportunidades.

O projeto consulta a API da Gupy, filtra vagas por palavras-chave configuráveis, evita notificações duplicadas com um banco H2 local e envia novas oportunidades diretamente para o Telegram.

## Principais Recursos

- **Consulta direta à API da Gupy:** usa `RestClient` do Spring para consumir dados em JSON sem depender de navegador ou ferramentas pesadas de web scraping.
- **Filtros configuráveis:** permite ajustar palavras-chave, termos bloqueados, modalidade, estado, limite de resultados e horários de execução.
- **Controle anti-duplicidade:** persiste vagas já enviadas em um banco H2 salvo em disco.
- **Execução agendada:** roda automaticamente por `cron`, com timezone configurado para `America/Sao_Paulo`.
- **Deploy com Docker:** inclui `Dockerfile` para execução em VPS ou servidores Linux.

## Tecnologias

- Java 21
- Spring Boot
- Spring Data JPA
- H2 Database
- Telegram Bot API
- Docker

## Configuração dos Filtros

Os filtros ficam em [`src/main/resources/application.properties`](src/main/resources/application.properties):

```properties
app.scheduler.zone=America/Sao_Paulo
app.telegram.test-on-startup=true

gupy.search.job-names= termos desejáveis que a vaga contenha (ex: java, spring, backend, estágio, etc.)
gupy.search.blocked-title-terms= termos que bloqueiam vagas indesejadas pelo título (ex: pleno, sênior, financeiro, etc.)
gupy.search.workplace-types=remote
gupy.search.state=
gupy.search.limit=20
gupy.search.cron=0 0 0,14,19 * * ?
gupy.search.base-url=https://employability-portal.gupy.io/api/v1/jobs
```

### Campos principais

| Campo | Descrição |
| --- | --- |
| `gupy.search.job-names` | Palavras-chave usadas na busca de vagas. |
| `gupy.search.blocked-title-terms` | Termos que bloqueiam vagas indesejadas pelo título. |
| `gupy.search.workplace-types` | Modalidade da vaga. Exemplo: `remote`, `hybrid` ou `on-site`. |
| `gupy.search.state` | Estado desejado. Deixe vazio para buscar no Brasil todo. |
| `gupy.search.limit` | Quantidade máxima de resultados por busca. |
| `gupy.search.cron` | Horários de execução automática. |

## Instalação e Uso Local

### Pré-requisitos

- Java 21 ou superior
- Maven instalado ou o wrapper `mvnw` incluído no projeto
- Bot do Telegram criado pelo [@BotFather](https://t.me/BotFather)
- ID do chat ou grupo que receberá as mensagens

### Variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto:

```env
TELEGRAM_TOKEN=seu_token_aqui
TELEGRAM_CHAT_ID=seu_chat_id_aqui
```

### Executar no Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Executar no Linux ou macOS

```bash
./mvnw spring-boot:run
```

## Deploy com Docker

O projeto inclui um `Dockerfile` para produção. Antes do deploy, gere o artefato da aplicação:

```bash
./mvnw clean package
```

No Windows:

```powershell
.\mvnw.cmd clean package
```

Construa a imagem:

```bash
docker build -t springsearch .
```

Execute o container com o arquivo `.env` e um volume para preservar o banco H2:

```bash
docker run -d \
  --name springsearch \
  --env-file .env \
  -v /home/ubuntu/data:/app/data \
  springsearch
```

## Estrutura do Projeto

```text
SpringSearch/
|-- data/                         # Banco H2 em arquivo
|-- src/main/java/                 # Código-fonte Java
|-- src/main/resources/            # Configurações da aplicação
|-- Dockerfile
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- readme.md
```