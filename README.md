# movie-service

API REST em Java com Spring Boot para gestão de filmes e atores, com persistência em **SQL Server** via Spring Data JPA.

Check Point 2 — Microservices and Web Engineering (2º semestre/2026).

## Integrante

- Victor Ruiz Vieira — RM559209

## Stack

- Java 17
- Spring Boot 4.0.3 (Web, Data JPA, Validation)
- Microsoft SQL Server 2022 (driver `mssql-jdbc`)
- springdoc-openapi (Swagger UI)
- Docker / Docker Compose

## Estrutura do projeto

```
movie-service
├── db/schema.sql                         script do banco (cria banco, tabelas e dados de exemplo)
├── docker-compose.yml                    SQL Server + inicialização do banco + API
├── Dockerfile                            build multi-stage da API
└── src/main/java/com/github/victoruizz/movies_service
    ├── Application.java                  classe principal
    ├── controllers/                      endpoints REST (MovieController, ActorController)
    ├── model/                            entidades JPA (Movie -> tabela movies, Actor -> tabela actors)
    ├── repository/                       repositórios Spring Data JPA
    └── exception/                        tratamento de erros de validação (HTTP 400)
```

## Pré-requisitos

- Java 17 ou superior (para rodar com o Maven Wrapper).
- Docker Desktop (para subir o SQL Server local).

## 1. Subir o SQL Server

```bash
docker compose up -d
```

Esse comando:

1. sobe um **SQL Server 2022** no container `movies-sqlserver`, na porta `1433`;
2. aguarda o banco ficar saudável e executa `db/schema.sql` (container `movies-sqlserver-init`), que cria o banco `movies`, as tabelas `movies` e `actors` e insere dados de exemplo.

Para conferir se o script rodou:

```bash
docker logs movies-sqlserver-init
```

### Dados de conexão do banco local

| Item | Valor |
|---|---|
| Servidor | `localhost` |
| Porta | `1433` |
| Banco | `movies` |
| Usuário | `sa` |
| Senha | `Movies_Cp2_2026` |
| JDBC URL | `jdbc:sqlserver://localhost:1433;databaseName=movies;encrypt=true;trustServerCertificate=true` |

Esses dados também servem para conectar por um cliente SQL (Azure Data Studio, DBeaver, SSMS), marcando a opção de confiar no certificado do servidor.

## 2. Executar a aplicação

### 2.1 Com o Maven Wrapper (SQL Server do passo 1)

Linux / macOS / Git Bash:

```bash
./mvnw spring-boot:run
```

Windows (PowerShell ou CMD):

```powershell
.\mvnw.cmd spring-boot:run
```

Ou gerando o JAR:

```bash
./mvnw clean package
java -jar target/movies-service-0.0.1-SNAPSHOT.jar
```

A API sobe em **http://localhost:8080**.

### 2.2 Tudo em Docker (SQL Server + API)

```bash
docker compose --profile app up -d --build
```

A API sobe no container `movies-api`, em **http://localhost:8080**, já apontando para o SQL Server do compose.

Para parar tudo:

```bash
docker compose --profile app down
```

Para apagar também os dados do banco, acrescente `-v`.

## 3. Configurar a conexão com o SQL Server

A conexão fica em `src/main/resources/application.properties` e pode ser trocada por variáveis de ambiente, sem alterar o código:

| Variável | Descrição | Valor padrão |
|---|---|---|
| `DB_URL` | JDBC URL do SQL Server | `jdbc:sqlserver://localhost:1433;databaseName=movies;encrypt=true;trustServerCertificate=true` |
| `DB_USER` | Usuário do banco | `sa` |
| `DB_PASSWORD` | Senha do banco | `Movies_Cp2_2026` |
| `DDL_AUTO` | Estratégia do Hibernate para o schema | `update` |
| `SERVER_PORT` | Porta HTTP da API | `8080` |

Formato da URL:

```
jdbc:sqlserver://HOST:PORTA;databaseName=NOME_DO_BANCO;encrypt=true;trustServerCertificate=true
```

### 3.1 Usando outro SQL Server (remoto ou o banco disponibilizado)

1. Crie as tabelas executando `db/schema.sql` no servidor (ou deixe `DDL_AUTO=update`, que cria as tabelas `movies` e `actors` automaticamente se não existirem; o banco em si precisa existir).
2. Informe as variáveis e execute a aplicação.

PowerShell:

```powershell
$env:DB_URL="jdbc:sqlserver://SERVIDOR:1433;databaseName=BANCO;encrypt=true;trustServerCertificate=true"
$env:DB_USER="usuario"
$env:DB_PASSWORD="senha"
.\mvnw.cmd spring-boot:run
```

Linux / macOS / Git Bash:

```bash
DB_URL="jdbc:sqlserver://SERVIDOR:1433;databaseName=BANCO;encrypt=true;trustServerCertificate=true" \
DB_USER=usuario DB_PASSWORD=senha ./mvnw spring-boot:run
```

Para Azure SQL, use `encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net`.

### 3.2 Tabelas

```sql
CREATE TABLE movies (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    release_year INT NOT NULL,
    rating FLOAT NULL
);

CREATE TABLE actors (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    birth_year INT NULL,
    nationality VARCHAR(50) NULL
);
```

## 4. Endpoints

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/movie` | Lista todos os filmes | 200 | |
| GET | `/movie/{id}` | Busca um filme por id | 200 | 404 |
| GET | `/movie/genre/{genre}` | Lista filmes de um gênero (sem diferenciar maiúsculas) | 200 | |
| POST | `/movie` | Cria um filme | 201 | 400 |
| PUT | `/movie/{id}` | Altera um filme | 200 | 400, 404 |
| DELETE | `/movie/{id}` | Exclui um filme | 204 | 404 |
| GET | `/actor` | Lista todos os atores | 200 | |
| GET | `/actor/{id}` | Busca um ator por id | 200 | 404 |
| GET | `/actor/nationality/{nationality}` | Lista atores de uma nacionalidade | 200 | |
| POST | `/actor` | Cria um ator | 201 | 400 |
| PUT | `/actor/{id}` | Altera um ator | 200 | 400, 404 |
| DELETE | `/actor/{id}` | Exclui um ator | 204 | 404 |

Campos de filme: `name` (obrigatório, até 100), `genre` (obrigatório, até 50), `releaseYear` (obrigatório), `rating` (0 a 10, opcional).
Campos de ator: `name` (obrigatório, até 100), `birthYear` (opcional), `nationality` (até 50, opcional).

### Swagger / OpenAPI

- Swagger UI: **http://localhost:8080/swagger-ui.html**
- OpenAPI JSON: **http://localhost:8080/v3/api-docs**

Pelo Swagger UI é possível testar todos os endpoints direto no navegador.

## 5. Roteiro de teste

Os exemplos usam `curl` (Git Bash, Linux, macOS ou CMD). No PowerShell, o equivalente é:

```powershell
Invoke-RestMethod http://localhost:8080/movie
Invoke-RestMethod -Method Post -Uri http://localhost:8080/movie -ContentType "application/json" -Body '{"name":"Tropa de Elite","genre":"Action","releaseYear":2007,"rating":8.0}'
Invoke-RestMethod -Method Delete -Uri http://localhost:8080/movie/5
```

Consultar os dados de exemplo:

```bash
curl http://localhost:8080/movie
curl http://localhost:8080/movie/1
curl http://localhost:8080/movie/genre/sci-fi
curl http://localhost:8080/actor/nationality/brazilian
```

Inserir:

```bash
curl -X POST http://localhost:8080/movie -H "Content-Type: application/json" -d "{\"name\":\"Tropa de Elite\",\"genre\":\"Action\",\"releaseYear\":2007,\"rating\":8.0}"
curl -X POST http://localhost:8080/actor -H "Content-Type: application/json" -d "{\"name\":\"Fernanda Montenegro\",\"birthYear\":1929,\"nationality\":\"Brazilian\"}"
```

Alterar (use o `id` retornado na inserção):

```bash
curl -X PUT http://localhost:8080/movie/5 -H "Content-Type: application/json" -d "{\"name\":\"Tropa de Elite\",\"genre\":\"Action\",\"releaseYear\":2007,\"rating\":8.1}"
```

Excluir:

```bash
curl -X DELETE http://localhost:8080/movie/5
```

Validação (retorna 400 com os campos inválidos):

```bash
curl -X POST http://localhost:8080/movie -H "Content-Type: application/json" -d "{\"genre\":\"Drama\"}"
```

### Conferir no SQL Server

```bash
docker exec movies-sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P Movies_Cp2_2026 -C -d movies -Q "SELECT * FROM movies; SELECT * FROM actors"
```

No Git Bash, prefixe o comando com `MSYS_NO_PATHCONV=1`.

## 6. Testes automatizados

```bash
./mvnw test
```

Os testes usam um banco H2 em memória em modo de compatibilidade com SQL Server (`src/test/resources/application.properties`), para não depender do servidor estar no ar. A aplicação em execução usa somente o SQL Server.

## 7. Repositório

- GitHub: https://github.com/victoruizz/movie-service
