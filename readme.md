# SpringSearch: Gupy Job Tracker

Bot em Java com Spring Boot que monitora vagas na Gupy, evita notificações duplicadas com PostgreSQL e envia alertas para um chat ou grupo do Telegram.

## Tecnologias

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Telegram Bot API
- Docker / Docker Compose

## Configuração

Crie um arquivo `.env` na raiz do projeto. Use `.env.example` como base:

```env
TELEGRAM_TOKEN=seu_token_aqui
TELEGRAM_CHAT_ID=seu_chat_id_aqui

POSTGRES_DB=springsearch
POSTGRES_USER=springsearch
POSTGRES_PASSWORD=troque_esta_senha
POSTGRES_PORT=5432
```

Os filtros da Gupy ficam em `src/main/resources/application.properties`:

```properties
gupy.search.job-names=estágio, estagiário, estagiária, dev, desenvolvedor, backend, pcd, deficiência, júnior, jr, trainee
gupy.search.blocked-title-terms=sênior, senior, pleno, financeiro, vendedor, sinistros, administrativo, comercial, advogado, consultora, consultor
gupy.search.workplace-types=remote
gupy.search.state=
gupy.search.limit=20
gupy.search.cron=0 0 0,14,19 * * ?
```

## Executar com Docker no WSL

Entre no WSL e acesse o projeto:

```bash
cd /mnt/c/Users/Rick/Documents/estudos/java/SpringSearch
```

Gere o JAR:

```bash
./mvnw clean package
```

Suba a aplicação e o PostgreSQL:

```bash
docker compose up -d --build
```

Ver logs:

```bash
docker compose logs -f app
```

Parar:

```bash
docker compose down
```

Remover também os dados do PostgreSQL:

```bash
docker compose down -v
```

## Executar localmente sem Docker

Suba um PostgreSQL local e configure as variáveis abaixo, ou use os valores padrão:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/springsearch
SPRING_DATASOURCE_USERNAME=springsearch
SPRING_DATASOURCE_PASSWORD=springsearch
```

Depois execute:

```bash
./mvnw spring-boot:run
```

## Estrutura

```text
SpringSearch/
|-- src/main/java/                 # Código-fonte Java
|-- src/main/resources/            # Configurações da aplicação
|-- Dockerfile
|-- docker-compose.yml
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- readme.md
```
