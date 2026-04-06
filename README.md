# LogisticaDoEvandro

Projeto backend pequeno, completo e didatico para estudo de consumo de API com Java + Spring Boot.

## Guia com prints

Documentacao ilustrada de Docker e Swagger:

- [`docs/swagger-guia.md`](/Users/evandropastorini/WorkSpace/WorkSpaceEvandroTeacher/LogisticaDoEvandro/docs/swagger-guia.md)
- [`docs/materiais/dicionario_api_basico.pdf`](/Users/evandropastorini/WorkSpace/WorkSpaceEvandroTeacher/LogisticaDoEvandro/docs/materiais/dicionario_api_basico.pdf)
- [`docs/materiais/exercicios_api_invoices_v2.pdf`](/Users/evandropastorini/WorkSpace/WorkSpaceEvandroTeacher/LogisticaDoEvandro/docs/materiais/exercicios_api_invoices_v2.pdf)

## Tecnologias

- Java 17
- Spring Boot 3
- Spring Security com JWT
- Spring Data JPA
- PostgreSQL
- Docker e Docker Compose
- Swagger / OpenAPI

## O que a API faz

- login com email e senha
- retorno de token JWT
- consulta do usuario autenticado
- CRUD completo de invoices
- atualizacao de status com regras de negocio
- listagem com filtros e paginacao
- seed inicial com usuario admin e invoices de exemplo

## Como subir o projeto

```bash
docker compose up --build
```

Depois disso:

- API: [http://localhost:8080](http://localhost:8080)
- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Healthcheck: [http://localhost:8080/api/v1/health](http://localhost:8080/api/v1/health)

## Credenciais iniciais

- Email: `admin@invoice.com`
- Senha: `123456`

## Fluxo rapido de teste

### 1. Fazer login

`POST /api/v1/auth/login`

```json
{
  "email": "admin@invoice.com",
  "password": "123456"
}
```

Exemplo de resposta:

```json
{
  "accessToken": "jwt-token-aqui",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": 1,
    "name": "Administrador",
    "email": "admin@invoice.com"
  }
}
```

### 2. Autorizar no Swagger

1. Abra o Swagger UI.
2. Execute o login.
3. Copie o valor de `accessToken`.
4. Clique em `Authorize`.
5. Informe `Bearer SEU_TOKEN`.

### 3. Testar endpoints protegidos

- `GET /api/v1/users/me`
- `GET /api/v1/invoices`
- `GET /api/v1/invoices/{id}`
- `POST /api/v1/invoices`
- `PUT /api/v1/invoices/{id}`
- `PATCH /api/v1/invoices/{id}/status`
- `DELETE /api/v1/invoices/{id}`

## Filtros da listagem

`GET /api/v1/invoices?status=PENDING&customerName=alpha&page=0&size=10&sortBy=createdAt&direction=desc`

## Regras de negocio implementadas

- numero da invoice deve ser unico
- amount deve ser maior que zero
- dueDate e obrigatorio
- customerName e obrigatorio
- status inicial na criacao e sempre `PENDING`
- invoice `PAID` nao pode voltar para `PENDING`
- invoice `CANCELED` nao pode virar `PAID`
- invoice cancelada nao pode ser editada via `PUT`

## Exemplo de criacao de invoice

`POST /api/v1/invoices`

```json
{
  "number": "INV-2026-0006",
  "customerName": "Empresa Nova",
  "description": "Implementacao inicial",
  "amount": 2500.00,
  "dueDate": "2026-04-28"
}
```

## Seed inicial

Ao subir o projeto pela primeira vez, a aplicacao cria automaticamente:

- 1 usuario administrador
- 5 invoices com status variados

## Estrutura do projeto

- `controller`
- `service`
- `repository`
- `entity`
- `dto`
- `config`
- `security`
- `exception`

## Variaveis de ambiente

O `docker-compose.yml` ja possui valores padrao. Se quiser customizar, copie `.env.example` para `.env` e altere os valores.
