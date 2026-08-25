# movie-service

API REST em Java Spring Boot para gestão de filmes e atores, com dois profiles de execução (`default` e `prd`), documentação Swagger/OpenAPI e imagem Docker publicada no Docker Hub.

## Integrante

- Victor Ruiz Vieira — RM559209

## Stack

- Java 17
- Spring Boot 4.0.3
- Spring Data JPA
- H2 em memória (profile `default`) / MySQL 8 (profile `prd`)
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

A aplicação sobe em http://localhost:8080 com o banco H2 em memória criado automaticamente.

### 2.2 Profile prd (MySQL externo, sem criação automática de banco ou tabelas)

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prd \
  -e DB_URL="jdbc:mysql://HOST:3306/NOME_DO_BANCO?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" \
  -e DB_USER=usuario \
  -e DB_PASSWORD=senha \
  vruizz/movie-service:latest
```

No Windows PowerShell, use crase (`` ` ``) no lugar de `\`.

Quando o MySQL estiver no host e a aplicação em container, use `host.docker.internal` como HOST.

No profile `prd` a aplicação **não cria** o banco nem as tabelas: o schema precisa existir previamente (ver seção 3.1).

## 3. Variáveis de ambiente

| Variável | Obrigatória | Descrição | Exemplo |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Não (default: `default`) | Profile Spring ativo | `prd` |
| `DB_URL` | Sim no profile `prd` | JDBC URL do MySQL | `jdbc:mysql://host.docker.internal:3306/movies?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USER` | Sim no profile `prd` | Usuário do banco | `root` |
| `DB_PASSWORD` | Sim no profile `prd` | Senha do banco | `root_pwd` |

No profile `default` nenhuma variável de ambiente é necessária.

### 3.1 Preparação do banco para o profile prd

Suba um MySQL e crie o banco e as tabelas antes de executar a aplicação:

```bash
docker run -d --name mysql-movies \
  -e MYSQL_ROOT_PASSWORD=root_pwd \
  -e MYSQL_DATABASE=movies \
  -p 3306:3306 \
  mysql:8.0
```

```sql
CREATE TABLE movies (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  genre VARCHAR(50) NOT NULL,
  release_year INT NOT NULL,
  rating DOUBLE,
  PRIMARY KEY (id)
);

CREATE TABLE actors (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  birth_year INT,
  nationality VARCHAR(50),
  PRIMARY KEY (id)
);
```

Exemplo aplicando o schema pelo container do MySQL:

```bash
docker exec -i mysql-movies mysql -uroot -proot_pwd movies < schema.sql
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
