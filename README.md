# Person Management API

API REST para cadastro e consulta de pessoas físicas e jurídicas, desenvolvida como resposta ao desafio técnico.

## Visão geral

A aplicação permite:

- inserir pessoas físicas e jurídicas
- consultar por ID
- consultar por CPF ou CNPJ
- listar registros
- remover pessoas

Cada pessoa possui:

- `email`
- uma identificação por documento
- `nome`, no caso de pessoa física
- `razaoSocial`, no caso de pessoa jurídica
- uma lista opcional de endereços

CPF e CNPJ devem ser únicos. Os documentos são tratados sem pontuação antes de serem persistidos.

Também existe carga inicial de dados feita via Liquibase, para a aplicação já subir com alguns registros fictícios.

## Stack utilizada

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- PostgreSQL
- Liquibase
- SpringDoc / Swagger UI
- Docker / Docker Compose

## Como executar

### Opção 1: com Docker Compose

Essa é a forma mais simples de subir o projeto.

```bash
cp .env.example .env
docker compose up --build
```

Depois disso, a API fica disponível em `http://localhost:8080`.

### Opção 2: rodando localmente

```bash
cp .env.example .env
```

Preencha o `.env` com as credenciais do seu banco PostgreSQL.

Exemplo:

```env
DB_URL=jdbc:postgresql://localhost:5432/person_management
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

Com isso configurado:

```bash
./gradlew bootRun
```

## Variáveis de ambiente

| Variável | Descrição |
|---|---|
| `DB_URL` | URL JDBC do PostgreSQL |
| `DB_USERNAME` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |

## Documentação da API

Com a aplicação em execução:

- Swagger UI: `http://localhost:8080/swagger-ui`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Endpoints

### Pessoas físicas

Base path: `/api/pessoas/fisicas`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/pessoas/fisicas` | cria uma pessoa física |
| `GET` | `/api/pessoas/fisicas` | lista todas |
| `GET` | `/api/pessoas/fisicas/{id}` | busca por ID |
| `GET` | `/api/pessoas/fisicas/cpf/{cpf}` | busca por CPF |
| `DELETE` | `/api/pessoas/fisicas/{id}` | remove por ID |

Exemplo de criação:

```bash
curl -X POST http://localhost:8080/api/pessoas/fisicas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "cpf": "52998224725",
    "email": "joao@email.com",
    "enderecos": [
      {
        "logradouro": "Rua das Flores",
        "numero": "123",
        "bairro": "Centro",
        "cidade": "São Paulo",
        "estado": "SP",
        "cep": "01310-100"
      }
    ]
  }'
```

### Pessoas jurídicas

Base path: `/api/pessoas/juridicas`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/pessoas/juridicas` | cria uma pessoa jurídica |
| `GET` | `/api/pessoas/juridicas` | lista todas |
| `GET` | `/api/pessoas/juridicas/{id}` | busca por ID |
| `GET` | `/api/pessoas/juridicas/cnpj/{cnpj}` | busca por CNPJ |
| `DELETE` | `/api/pessoas/juridicas/{id}` | remove por ID |

Exemplo de criação:

```bash
curl -X POST http://localhost:8080/api/pessoas/juridicas \
  -H "Content-Type: application/json" \
  -d '{
    "razaoSocial": "Tech Solutions Ltda",
    "cnpj": "11222333000181",
    "email": "contato@techsolutions.com.br",
    "enderecos": []
  }'
```

## Campos obrigatórios

Pessoa física:

- `nome`
- `cpf`
- `email`

Pessoa jurídica:

- `razaoSocial`
- `cnpj`
- `email`

Endereços são opcionais.

## Respostas de erro

A API retorna um corpo padronizado para erros. Exemplo:

```json
{
  "timestamp": "2025-01-15T10:30:00",
  "status": 400,
  "message": "CPF já cadastrado: 52998224725",
  "errors": null
}
```

Em erros de validação, o campo `errors` vem preenchido com os detalhes:

```json
{
  "timestamp": "2025-01-15T10:30:00",
  "status": 400,
  "message": "Dados inválidos",
  "errors": [
    "CPF inválido",
    "não deve estar em branco"
  ]
}
```

## Dados iniciais

Na subida da aplicação, o banco recebe alguns registros fictícios via Liquibase:

| Tipo | Nome / Razão Social | Documento |
|---|---|---|
| Pessoa Física | João Silva | 52998224725 |
| Pessoa Física | Maria Souza | 12345678909 |
| Pessoa Física | Carlos Pereira | 03340696029 |
| Pessoa Jurídica | Tech Solutions Ltda | 11222333000181 |
| Pessoa Jurídica | Comércio Global S.A. | 22333444000181 |

Para conferir:

```bash
curl http://localhost:8080/api/pessoas/fisicas
curl http://localhost:8080/api/pessoas/juridicas
```

## Testes

Para executar os testes:

```bash
./gradlew test
```

Hoje o projeto possui:

- testes de integração com MockMvc
- testes unitários de serviço
- testes simples de domínio

Os testes usam H2 em memória, então não dependem de PostgreSQL rodando localmente.
