# Padrões de Desenvolvimento

## Objetivo
Este documento define **como** o time deve desenvolver a API de venda de veículos: convenções, estilo, organização do código, práticas de API e regras técnicas obrigatórias.

---

## Requisitos obrigatórios (premissas)
- **Java:** 21 (LTS)
- **Arquitetura:** **Clean Architecture** (camadas e regras de dependência)
- **DTOs:** usar **`record`** para DTOs (request/response)
- **Retornos:** usar **`Optional<T>`** para métodos que podem não retornar valor
- **Coleções:** usar **Stream API** para filtros/ordenações (sem loops manuais quando a intenção for transformação/filtragem)
- **Validação:** usar **`jakarta.validation`** nos inputs (requests)
- **Resposta padrão JSON:** envelope padronizado para sucesso/erro
- **Qualidade:** SOLID + código limpo
- **Testes:** desejáveis (recomendados), mas **não obrigatórios**

---

## Organização do projeto (Clean Architecture + Spring MVC)
### Regra de dependência (obrigatória)
O código deve obedecer a direção de dependência:
- **Web/Infra → Application → Domain**
- **Domain** não depende de Spring, JPA, frameworks ou libs de infraestrutura.
- **Application** (use-cases) não depende de Web (controllers) e não conhece detalhes do banco.
- **Infra** implementa portas (interfaces) definidas pelas camadas internas.

### Estrutura de pacotes (sugestão obrigatória de macroestrutura)
> O nome do groupId/package base é livre, mas a estrutura abaixo deve ser mantida.

```
com.suaempresa.vehiclesales
├── domain
│   ├── model
│   ├── valueobject
│   ├── enum
│   ├── exception
│   └── repository (interfaces/ports)
├── application
│   ├── usecase
│   ├── service (orquestração de casos de uso, sem regras de infra)
│   └── dto (records usados internamente pela camada application, se necessário)
├── infrastructure
│   ├── persistence
│   │   ├── entity (JPA)
│   │   ├── repository (Spring Data)
│   │   └── mapper (domain <-> entity)
│   ├── security (JWT/OAuth2 config)
│   └── bootstrap (dataset fake)
└── web
    ├── controller
    ├── request (records)
    ├── response (records)
    ├── mapper (request/response <-> application)
    └── advice (exception handling)
```

---

## Padrões de código
### Convenções de nomenclatura
- **Classes:** `PascalCase`
- **Métodos/variáveis:** `camelCase`
- **Constantes:** `UPPER_SNAKE_CASE`
- **Endpoints:** plural e em inglês conforme especificação (`/vehicles`, `/sales`, etc.)
- **Enums:** `EnumName` e valores em `UPPER_SNAKE_CASE`

### Imutabilidade e efeitos colaterais
- Prefira objetos imutáveis no **Domain** (entidades e value objects).
- Services/UseCases devem ser **side-effect aware**: efeitos externos (DB, clock, crypto, etc.) entram via **interfaces/ports**.

### `record` para DTOs (obrigatório)
- **Requests e Responses** são `record`.
- DTOs não devem conter lógica de negócio.
- DTOs de request devem conter *apenas* campos necessários ao endpoint.

### Uso de `Optional` (obrigatório)
- Métodos de consulta que podem retornar “não encontrado” devem retornar `Optional<T>`.
- **Nunca** retorne `null`.
- **Nunca** use `Optional` como atributo de classe; apenas como retorno/variável local.

### Uso de Stream (obrigatório quando aplicável)
- Para **filtragem** e **ordenação** (ex.: lista de veículos por preço/ano/marca), usar Stream.
- Evitar `for`/`while` quando a intenção for transformação declarativa.

---

## API: padrões de resposta JSON (obrigatório)
### Envelope de sucesso
- Toda resposta de sucesso deve seguir:
```json
{
  "timestamp": "2026-02-07T12:00:00-03:00",
  "path": "/vehicles/10",
  "data": { },
  "meta": { }
}
```

### Envelope de erro
- Erros devem seguir:
```json
{
  "timestamp": "2026-02-07T12:00:00-03:00",
  "path": "/vehicles",
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Request inválida",
    "details": [
      { "field": "price", "message": "must be greater than 0" }
    ]
  }
}
```

### Regras do envelope
- `timestamp` e `path` sempre presentes.
- `meta` é opcional e usado para paginação/ordenação (ex.: `page`, `size`, `sort`).
- `error.code` deve ser **estável** (string enum-like) para facilitar o frontend.

---

## Validação de entrada (jakarta.validation) — obrigatório
- Todos os requests devem ser validados com annotations em records.
- Controllers devem usar `@Valid` nos parâmetros.
- Violações de validação devem ser convertidas para `VALIDATION_ERROR` no envelope padrão.

---

## Tratamento de erros (obrigatório)
Implementar um `@ControllerAdvice` para:
- **404**: recurso não encontrado (`NOT_FOUND`)
- **400**: validação (`VALIDATION_ERROR`)
- **409**: conflito (ex.: veículo já vendido) (`CONFLICT`)
- **401/403**: segurança (`UNAUTHORIZED`/`FORBIDDEN`)
- **500**: erro inesperado (`INTERNAL_ERROR`)

---

## Logging (obrigatório)
- Usar `slf4j` (logback padrão do Spring Boot).
- Logar:
  - início/fim de request (nível INFO, com `path`, `status`, `latency`)
  - falhas de negócio (WARN)
  - exceções inesperadas (ERROR)
- **Nunca** logar senha, token JWT, dados sensíveis.

---

## Segurança (obrigatório)
- Autenticação stateless via JWT e suporte a OAuth2 conforme stack.
- Roles/permissões devem ser validadas no Spring Security.
- Controllers devem declarar acesso com `@PreAuthorize` (ou config equivalente), evitando lógica de permissão dentro do método.

---

## Testes (recomendado, não obrigatório)
Mesmo não sendo obrigatórios, quando existirem devem seguir:
- Unitários para `domain` e `application`
- Integração para `infrastructure` (repository) e `web` (controllers)
- Frameworks recomendados no `tech-stack.md`

---

## Checklist de Pull Request (obrigatório)
- [ ] Compila no Java 21
- [ ] Requests validados com `jakarta.validation`
- [ ] Retorno respeita envelope JSON padrão
- [ ] Sem `null` retornado
- [ ] Dependências respeitam a regra (Web/Infra → Application → Domain)
- [ ] Sem logs de dados sensíveis
