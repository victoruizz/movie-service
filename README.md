# movie-service

API REST em Java Spring Boot para gestão de filmes e atores, com dois profiles de execução (`default` e `prd`), documentação Swagger/OpenAPI e imagem Docker publicada no Docker Hub.

## Stack

- Java 17
- Spring Boot 4.0.3
- Spring Data JPA
- H2 em memória (profile `default`) / PostgreSQL (profile `prd`)
- springdoc-openapi (Swagger UI)
- Docker

## Pré-requisitos

- Docker instalado e em execução.

## 1. Download da imagem

```bash
docker pull vruizz/movie-service:latest
```

## 2. Execução

### 2.1 Profile default (H2 em memória — não precisa de banco externo)

```bash
docker run --rm -p 8080:8080 vruizz/movie-service:latest
```

### 2.2 Profile prd (PostgreSQL externo, sem criação automática de schema)

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prd \
  -e DB_URL=jdbc:postgresql://HOST:5432/NOME_DO_BANCO \
  -e DB_USER=usuario \
  -e DB_PASSWORD=senha \
  vruizz/movie-service:latest
```

No Windows PowerShell, use crase (`` ` ``) no lugar de `\`.

Quando o PostgreSQL estiver no host e a aplicação em container, use `host.docker.internal` como HOST.

## 3. Variáveis de ambiente

| Variável | Obrigatória | Descrição | Exemplo |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Não (default: `default`) | Profile Spring ativo | `prd` |
| `DB_URL` | Sim no profile `prd` | JDBC URL do PostgreSQL | `jdbc:postgresql://db:5432/movies` |
| `DB_USER` | Sim no profile `prd` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Sim no profile `prd` | Senha do banco | `postgres` |

No profile `prd`, a aplicação **não cria** o banco nem as tabelas — o schema deve existir previamente.

### 3.1 Schema esperado no profile prd

```sql
CREATE TABLE movies (
  id bigserial PRIMARY KEY,
  name varchar(100) NOT NULL,
  genre varchar(50) NOT NULL,
  release_year integer NOT NULL,
  rating double precision
);

CREATE TABLE actors (
  id bigserial PRIMARY KEY,
  name varchar(100) NOT NULL,
  birth_year integer,
  nationality varchar(50)
);
```

## 4. Swagger / OpenAPI

Após subir o container, acesse:

- Swagger UI: **http://localhost:8080/swagger-ui.html**
- OpenAPI JSON: **http://localhost:8080/v3/api-docs**

## 5. Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/movie` | Lista todos os filmes |
| GET | `/movie/{id}` | Busca um filme por id |
| POST | `/movie` | Cria um filme |
| PUT | `/movie/{id}` | Atualiza um filme |
| DELETE | `/movie/{id}` | Remove um filme |
| GET | `/actor` | Lista todos os atores |
| GET | `/actor/{id}` | Busca um ator por id |
| POST | `/actor` | Cria um ator |
| PUT | `/actor/{id}` | Atualiza um ator |
| DELETE | `/actor/{id}` | Remove um ator |

Exemplo de criação:

```bash
curl -X POST http://localhost:8080/movie \
  -H "Content-Type: application/json" \
  -d '{"name":"Interstellar","genre":"Sci-Fi","releaseYear":2014,"rating":8.7}'
```

## 6. Repositórios

- **GitHub:** https://github.com/victoruizz/movie-service
- **Docker Hub:** https://hub.docker.com/r/vruizz/movie-service
