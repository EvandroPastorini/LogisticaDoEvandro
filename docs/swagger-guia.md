# Guia com Prints: Docker e Swagger

Este guia foi pensado para um iniciante subir o projeto e testar a API pelo navegador.

Observacao:

- O projeto usa `8080` por padrao para a API e `5432` para o PostgreSQL.
- Nas imagens abaixo o Swagger aparece em `8081`, porque a maquina usada para gerar os prints ja tinha algo rodando em `8080`.

## 1. Subindo o projeto com Docker

Use este comando na raiz do projeto:

```bash
docker compose up --build
```

Depois que os containers subirem, voce pode:

- conferir o status com `docker compose ps`
- abrir o Swagger em `http://localhost:8080/swagger-ui/index.html`
- parar tudo com `docker compose down`

![Como subir com Docker](./images/01-docker-como-subir.png)

Se a porta `8080` ou `5432` estiver ocupada, crie um arquivo `.env` e ajuste, por exemplo:

```env
APP_PORT=8081
DB_PORT=5434
```

## 2. Abrindo o Swagger

Com a aplicacao no ar, abra:

```text
http://localhost:8080/swagger-ui/index.html
```

No Swagger voce vera os grupos:

- `Auth`
- `Invoices`
- `Users`

![Tela inicial do Swagger](./images/02-swagger-home.png)

## 3. Fazendo login

Abra o endpoint `POST /api/v1/auth/login`, clique em `Try it out` e envie:

```json
{
  "email": "admin@invoice.com",
  "password": "123456"
}
```

Esse endpoint retorna o `accessToken` JWT que sera usado nos endpoints protegidos.

![Endpoint de login no Swagger](./images/03-swagger-login-endpoint.png)

## 4. Autorizando no Swagger

Depois de fazer login:

1. copie o valor de `accessToken`
2. clique em `Authorize` no topo da tela
3. cole somente o token JWT no campo
4. clique em `Authorize`
5. feche a janela

Como a seguranca foi configurada como `HTTP Bearer`, o Swagger monta o header corretamente para voce.

![Janela de autorizacao do Swagger](./images/04-swagger-authorize-modal.png)

## 5. Testando endpoint protegido

Depois de autorizar, voce ja pode testar endpoints protegidos como:

- `GET /api/v1/users/me`
- `GET /api/v1/invoices`
- `GET /api/v1/invoices/{id}`
- `POST /api/v1/invoices`
- `PUT /api/v1/invoices/{id}`
- `PATCH /api/v1/invoices/{id}/status`
- `DELETE /api/v1/invoices/{id}`

No exemplo abaixo, o Swagger executa `GET /api/v1/invoices` e mostra a resposta da API na propria tela.

![Execucao do endpoint de invoices](./images/05-swagger-invoices-execute.png)

## 6. Fluxo recomendado para estudo

Se o objetivo for aprender consumo de API, este e um bom caminho:

1. subir tudo com `docker compose up --build`
2. abrir o Swagger
3. executar o login
4. copiar o JWT
5. autorizar no Swagger
6. testar `GET /api/v1/users/me`
7. testar `GET /api/v1/invoices`
8. criar uma nova invoice com `POST`
9. alterar status com `PATCH`
10. excluir uma invoice com `DELETE`

## 7. Credenciais iniciais

Use estas credenciais para os testes:

- Email: `admin@invoice.com`
- Senha: `123456`

## 8. Materiais complementares

Para apoiar os estudos junto com o projeto, estes PDFs tambem foram adicionados a documentacao:

- [Dicionario Basico de API](./materiais/dicionario_api_basico.pdf)
- [Exercicios de API Invoices](./materiais/exercicios_api_invoices_v2.pdf)

Sugestao de uso:

1. leia o dicionario para revisar os termos principais
2. suba o projeto com Docker
3. use o Swagger para testar os endpoints
4. resolva os exercicios usando esta API como base
