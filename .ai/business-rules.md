# business-rules.md — Regras de Negócio e Domínio

## Escopo do produto
A aplicação expõe uma **API REST** para um sistema de venda de veículos, cobrindo:
- autenticação e cadastro de usuários
- gestão de veículos (cadastrar, editar, remover, consultar)
- busca/listagem com filtros (preço, marca, ano, etc.)
- compra de veículo (registro de venda)
- consulta de vendas

---

## Tipos de usuários e permissões
### Usuário Anônimo
- Visualizar listagem de veículos
- Buscar e filtrar veículos
- Visualizar detalhes do veículo

### Usuário Autenticado
- Todas as permissões do anônimo
- Cadastrar e editar o próprio perfil
- Iniciar processo de compra
- Visualizar histórico de compras

> A autorização deve ser aplicada no backend via Spring Security (roles/permissões), sem depender do frontend.

---

## Domínio (entidades)
### USUARIO
Campos mínimos:
- `id` (int)
- `nome` (string)
- `email` (string; único)
- `senha` (string; armazenada com hash)
- `tipo` (string; representa o papel/role do usuário)

### VEICULO
Campos mínimos:
- `id` (int)
- `marca` (string)
- `modelo` (string)
- `ano` (int)
- `preco` (decimal)
- `status` (string; ex.: disponível, reservado, vendido)

### VENDA
Campos mínimos:
- `id` (int)
- `data` (date)
- `valor` (decimal)
- `status` (string; ex.: criada, confirmada, cancelada)

Relacionamentos:
- USUARIO cadastra VEICULO
- USUARIO realiza VENDA
- VEICULO é vendido_em VENDA

---

## Regras de negócio (claras e verificáveis)
### Regras de Usuário
1. **Email é único**: não pode existir dois usuários com o mesmo email.
2. **Senha não é retornada** em respostas da API (nem parcial, nem mascarada).
3. **Usuário autenticado só pode editar o próprio perfil** (quando aplicável).

### Regras de Veículo
1. Um veículo possui um **status** que define se pode ser comprado.
2. **A listagem de veículos deve suportar filtros e ordenação** (por exemplo: preço, marca, ano).  
   - Filtros devem ser combináveis quando enviados juntos.
3. Operações de **criação/edição/exclusão** de veículos exigem autenticação e autorização (role apropriada).

### Regras de Venda (processo de compra)
1. Uma venda deve sempre estar associada a:
   - um **usuário comprador**
   - um **veículo**
2. **Um veículo não pode ser vendido mais de uma vez**.
3. Ao criar uma venda (compra), o sistema deve:
   - validar que o veículo existe
   - validar que o veículo está em estado comprável (não vendido)
   - registrar a VENDA com `valor` consistente com o preço do veículo no momento da venda
4. Histórico:
   - usuário autenticado pode listar suas compras (ou filtrar por usuário, conforme autorização)

### Regras de consistência
- Em condição de concorrência (duas compras simultâneas do mesmo veículo), deve existir proteção contra dupla venda (ex.: estratégia transacional/lock definida pelo time).

---

## Endpoints existentes (contrato de API)
> Os endpoints abaixo são **obrigatórios** e definem o contrato mínimo.

### Autenticação
- `POST /auth/login`
- `POST /auth/register`

### Usuários
- `GET /users`
- `GET /users/{id}`

### Veículos
- `GET /vehicles`
- `GET /vehicles/{id}`
- `POST /vehicles`
- `PUT /vehicles/{id}`
- `DELETE /vehicles/{id}`

### Vendas
- `POST /sales`
- `GET /sales`
- `GET /sales/{id}`

---

## Padrões de entrada/saída (aplicação)
- Todos os endpoints devem respeitar:
  - validação de input com `jakarta.validation`
  - envelope JSON padrão (sucesso/erro) definido em `standards.md`
  - status HTTP coerentes:
    - 200/201 em sucesso
    - 400 validação
    - 401/403 segurança
    - 404 não encontrado
    - 409 conflito (ex.: veículo já vendido)

---

## Fluxo principal (referência de comportamento)
1. Cliente consulta veículos: `GET /vehicles`
2. Cliente escolhe um veículo e inicia compra: `POST /sales`
3. Sistema registra venda e confirma a operação

> A implementação detalhada do fluxo (transações, locks, idempotência) é decisão de implementação, mas as validações e invariantes acima são obrigatórias.
