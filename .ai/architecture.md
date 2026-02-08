# Arquitetura do Projeto

## Visão geral
Este projeto é uma **API REST** para venda de veículos, com backend em **Spring MVC** e persistência em **MySQL**. A arquitetura combina:
- **Arquitetura em camadas (Spring MVC):** Controllers → Application/Services → Infra/Persistence
- **Clean Architecture:** separação clara entre Domain, Application, Web e Infrastructure

As funcionalidades e componentes principais (usuários, veículos e vendas) estão alinhados ao documento de referência.

---

## Contexto funcional (alto nível)
A API cobre:
- Cadastro e login de usuários
- CRUD de veículos
- Listagem e busca de veículos (filtros por preço, marca, ano)
- Detalhe do veículo
- Processo de compra (venda)

---

## Diagrama de arquitetura (camadas)
```mermaid
flowchart LR
  FE[Frontend Web/Mobile] -->|HTTP/JSON| API[API REST - Spring Boot - Spring MVC]
  API -->|JPA| DB[(MySQL)]

  subgraph API
    WEB[Web Layer<br/>Controllers + DTOs + Advice]
    APP[Application Layer<br/>Use Cases + Orquestração]
    DOM[Domain Layer<br/>Modelos + Regras + Ports]
    INFRA[Infrastructure Layer<br/>Persistence + Security + Bootstrap]
    WEB --> APP --> DOM
    WEB --> INFRA
    INFRA --> DOM
  end
```

---

## Componentes (responsabilidades)
### Web Layer (Spring MVC)
- Receber HTTP requests e validar inputs (`jakarta.validation`)
- Converter request/response para o padrão JSON definido em `standards.md`
- Invocar casos de uso (Application)
- Não conter regras de negócio

### Application Layer
- Implementar **casos de uso** (ex.: cadastrar veículo, buscar veículos com filtros, comprar veículo)
- Orquestrar chamadas ao domínio e às portas (repositories/ports)
- Aplicar regras de consistência transacional (quando necessário)
- Não conhecer Spring MVC, nem anotações de controller

### Domain Layer
- Entidades e Value Objects do domínio (Usuário, Veículo, Venda)
- Regras de negócio (ex.: veículo não pode ser vendido duas vezes)
- Contratos (ports) para persistência e serviços externos

### Infrastructure Layer
- Implementações concretas das portas (ex.: repositories via Spring Data JPA)
- Configuração de segurança (JWT/OAuth2)
- Bootstrap do sistema (dataset fake)
- Integração com MySQL e migrações

---

## Inicializador com dataset fake (obrigatório)
### Objetivo
Garantir que o ambiente local/dev suba com dados mínimos para:
- listar veículos
- testar filtros/ordenação
- simular compra

### Regras
- Implementar em `infrastructure.bootstrap`
- Executar **somente** em ambiente de desenvolvimento:
  - por **Spring Profile** (ex.: `dev`)
  - e/ou por flag em `application.yml`
- Dataset mínimo sugerido:
  - 2 usuários (1 admin, 1 buyer)
  - 10 veículos variando marca/ano/preço/status
  - 2 vendas associadas a veículos vendidos

---

## Banco de dados (MySQL)
### Entidades e relacionamentos (conforme referência)
- USUARIO cadastra VEICULO
- USUARIO realiza VENDA
- VEICULO é vendido em VENDA

> O desenho exato de tabelas/colunas fica na camada de persistência, mas o contrato de domínio deve preservar os relacionamentos.

```mermaid
erDiagram
  USUARIO ||--o{ VEICULO : cadastra
  USUARIO ||--o{ VENDA : realiza
  VEICULO ||--|| VENDA : vendido_em

  USUARIO {
    int id
    string nome
    string email
    string senha
    string tipo
  }
  VEICULO {
    int id
    string marca
    string modelo
    int ano
    decimal preco
    string status
  }
  VENDA {
    int id
    date data
    decimal valor
    string status
  }
```

---

## Segurança (autenticação e autorização)
- Autenticação **stateless** com **JWT**
- Suporte a OAuth2 (conforme configuração definida no tech stack)
- Validação de roles/permissões no Spring Security
- Proteções esperadas:
  - SQL Injection mitigado pelo uso de JPA/Hibernate
  - validação de input (jakarta.validation)
  - tratamento consistente de erros (não vazar detalhes internos)

---

## Observabilidade mínima (local)
- Logs estruturados (ver `standards.md`)
- Health endpoint via Actuator (recomendado) para validar subida do serviço e conexão com DB

---

## Execução local (Docker)
As imagens mínimas para rodar local:
- **MySQL:** `mysql:8.0`
- **Aplicação:** `eclipse-temurin:21-jre` (runtime) ou `eclipse-temurin:21-jdk` (build)

O `tech-stack.md` inclui um `docker-compose` de referência.
