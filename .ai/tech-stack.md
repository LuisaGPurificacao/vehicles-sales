# Tecnologias, Versões e Dependências

## Versões obrigatórias
- **Java:** 21
- **Spring Boot:** 3.3.x (compatível com Java 21)
- **Maven:** 3.9.6+
- **Banco de dados:** MySQL 8.0
- **Configuração:** `application.yml` (obrigatório)

---

## Backend (Spring Boot)
### Módulos do Spring (aprovados)
**Aprovadas (padrão do projeto)**
- `spring-boot-starter-web` (Spring MVC / REST)
- `spring-boot-starter-validation` (jakarta.validation)
- `spring-boot-starter-data-jpa` (Hibernate/JPA)
- `spring-boot-starter-security` (autorização/segurança)
- `spring-boot-starter-oauth2-resource-server` (JWT via OAuth2 Resource Server)
- `mysql-connector-j` (driver MySQL)

**Opcionais (podem ser usados mediante necessidade clara)**
- `spring-boot-starter-actuator` (health/metrics)
- `flyway-core` (migração de schema; recomendado se houver evolução do banco)
- `springdoc-openapi-starter-webmvc-ui` (documentação OpenAPI/Swagger)
- `mapstruct` (mapeamento DTO <-> Domain, se o time preferir)
- `spring-boot-starter-test` (testes — desejáveis)
- `testcontainers` (integração com MySQL local em testes)

**Proibidas (não usar)**
- `spring-boot-starter-webflux` (arquitetura reativa não faz parte do escopo)
- `springfox` (biblioteca antiga/incompatibilidades comuns)
- `gson` (padronizar Jackson do Spring Boot)
- Qualquer dependência `javax.*` (usar `jakarta.*`)
- Frameworks de ORM alternativos (MyBatis, etc.) — manter JPA/Hibernate

---

## Padrões de serialização JSON
- Jackson (padrão do Spring Boot)
- Configurar timezone e formato padrão em `application.yml`
- Respostas sempre seguem o envelope definido em `standards.md`

---

## Banco de dados
- **MySQL 8.0**
- Acesso via Spring Data JPA
- Conexão configurada via `application.yml`

---

## Infra (Docker local)
### Imagens necessárias
- `mysql:8.0`
- `eclipse-temurin:21-jre` (runtime) / `eclipse-temurin:21-jdk` (build)

### docker-compose (referência)
> Ajuste nomes/portas conforme necessidade do time, mantendo MySQL 8 e variáveis obrigatórias.

```yaml
version: "3.9"
services:
  mysql:
    image: mysql:8.0
    container_name: vehiclesales-mysql
    ports:
      - "3306:3306"
    environment:
      MYSQL_DATABASE: vehiclesales
      MYSQL_USER: vehiclesales
      MYSQL_PASSWORD: vehiclesales
      MYSQL_ROOT_PASSWORD: root
    command: ["--default-authentication-plugin=mysql_native_password"]
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-proot"]
      interval: 10s
      timeout: 5s
      retries: 10

  api:
    image: eclipse-temurin:21-jre
    container_name: vehiclesales-api
    depends_on:
      mysql:
        condition: service_healthy
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: dev
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/vehiclesales?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: vehiclesales
      SPRING_DATASOURCE_PASSWORD: vehiclesales
    # A forma de build/run é definida pelo time (Dockerfile + jar),
    # mas a imagem runtime para execução local é esta.

volumes:
  mysql_data:
```

---

## Configuração (application.yml)
### Obrigatório (chaves mínimas)
- `server.port`
- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `spring.jpa.hibernate.ddl-auto` (definir estratégia do projeto)
- `spring.jpa.properties.hibernate.dialect` (MySQL)
- `spring.security.oauth2.resourceserver.jwt.*` (chaves/issuer conforme estratégia)
- Flag/Profile para **bootstrap dataset fake**

---

## Frontend (fora do escopo de implementação deste repositório)
O documento de referência menciona React no frontend. Este repositório é focado no backend (API). Caso exista um repositório separado, manter:
- React 18+
- Comunicação HTTP/JSON com a API
