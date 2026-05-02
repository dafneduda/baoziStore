# Baozi Store — API REST

API REST para controle simples de **clientes**, **produtos** e **pedidos** da *Baozi Store* (loja fictícia de pãozinho chinês). Projeto acadêmico em **Java** com **Spring Boot**, seguindo **REST** e organização em camadas **MVC** (model, repository, service, controller).

---

## Requisitos

| Item | Versão / observação |
|------|---------------------|
| Java | 17 |
| Maven | Wrapper incluído (`./mvnw`) |
| Banco | **H2** em memória (dados perdidos ao encerrar a aplicação) |

---

## Stack técnica

- **Spring Boot** 3.5.14  
- **Spring Web** — endpoints REST (JSON)  
- **Spring Data JPA** — persistência  
- **Hibernate** — ORM  
- **H2** — banco relacional em memória  
- **Lombok** — redução de boilerplate nas entidades  
- **Maven** — build e dependências  

---

## Estrutura do projeto (pacotes)

```
com.baoziStore
├── BaoziStoreApplication.java    # Classe principal Spring Boot
├── controller/                    # Camada web — REST
├── service/                       # Regras de negócio e validações
├── repository/                    # Spring Data JPA
├── model/                         # Entidades JPA
└── dto/                           # Objetos de transferência (ex.: corpo de pedido)
```

---

## Entidades e campos

### Cliente (`ClienteEntity`)

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | `Long` | Identificador (gerado pelo banco) |
| `nome` | `String` | Nome do cliente (**obrigatório** no cadastro/edição) |
| `clienteDesde` | `LocalDate` | Data de cadastro do cliente (**obrigatório**) |

### Produto (`ProdutoEntity`)

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | `Long` | Identificador |
| `nome` | `String` | Nome do produto (**obrigatório**) |
| `preco` | `BigDecimal` | Preço (**obrigatório**, ≥ 0) |
| `estoque` | `Boolean` | Indica disponibilidade em estoque (**obrigatório**: `true` ou `false`) |

### Pedido (`PedidoEntity`)

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | `Long` | Identificador |
| `clienteEntity` | `ClienteEntity` | Cliente (relação **N:1**) |
| `produtoEntity` | `ProdutoEntity` | Produto (relação **N:1**) |
| `quantidade` | `Integer` | Quantidade comprada (≥ 1) |

Cada pedido associa **um cliente**, **um produto** e a **quantidade** (modelo simplificado: um item por pedido).

---

## Endpoints da API

Base URL típica em desenvolvimento: `http://localhost:8080`

### Clientes — `/clientes`

| Método | Caminho | Descrição |
|--------|---------|-----------|
| `GET` | `/clientes` | Lista todos os clientes |
| `GET` | `/clientes/{id}` | Busca cliente por id |
| `POST` | `/clientes` | Cria cliente |
| `PUT` | `/clientes/{id}` | Atualiza cliente |
| `DELETE` | `/clientes/{id}` | Remove cliente |

**Exemplo de corpo (POST / PUT):**

```json
{
  "nome": "Nome Sobrenome123456",
  "clienteDesde": "2026-01-15"
}
```

No **POST**, não é necessário enviar `id` (é ignorado para forçar novo registro).

---

### Produtos — `/produtos`

| Método | Caminho | Descrição |
|--------|---------|-----------|
| `GET` | `/produtos` | Lista todos os produtos |
| `GET` | `/produtos/{id}` | Busca produto por id |
| `POST` | `/produtos` | Cria produto |
| `PUT` | `/produtos/{id}` | Atualiza produto |
| `DELETE` | `/produtos/{id}` | Remove produto |

**Exemplo de corpo (POST / PUT):**

```json
{
  "nome": "Baozi recheado",
  "preco": 14.90,
  "estoque": true
}
```

---

### Pedidos — `/pedidos`

| Método | Caminho | Descrição |
|--------|---------|-----------|
| `GET` | `/pedidos` | Lista todos os pedidos |
| `GET` | `/pedidos/{id}` | Busca pedido por id |
| `POST` | `/pedidos` | Cria pedido |
| `PUT` | `/pedidos/{id}` | Atualiza pedido (cliente, produto e quantidade) |
| `DELETE` | `/pedidos/{id}` | Remove pedido |

**Corpo JSON (POST e PUT)** — sempre no formato **plano** (`PedidoRequest`):

```json
{
  "clienteId": 1,
  "produtoId": 1,
  "quantidade": 3
}
```

- `clienteId` e `produtoId` devem existir no banco (crie cliente e produto antes).  
- **PUT** usa o **mesmo formato** do POST para trocar cliente, produto e quantidade de uma vez.

A resposta serializa o pedido com `clienteEntity` e `produtoEntity` aninhados (objetos completos).

---

## Códigos HTTP e mensagens de erro

- Respostas de sucesso: `200 OK`, `201 Created` (criações), `204 No Content` (exclusões).  
- **404**: recurso não encontrado — mensagens como *"Nenhum cliente encontrado para o id X"* (quando aplicável).  
- **400**: validação — campos obrigatórios ausentes ou regras de negócio (ex.: quantidade &lt; 1, preço negativo).  

No `application.properties` está configurado `server.error.include-message=always`, para o campo `message` aparecer no JSON de erro (útil no **Postman** e na documentação do trabalho).

---

## Como executar

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

Ou gerar o JAR e executar:

```bash
./mvnw clean package
java -jar target/baoziStore-1.0.0.jar
```

A API sobe, por padrão, na porta **8080**.

---

## Console H2 (banco em memória)

Com a aplicação rodando:

- URL: `http://localhost:8080/h2-console`  
- **JDBC URL:** `jdbc:h2:mem:baozi`  
- **Usuário:** `sa`  
- **Senha:** *(vazio)*  

Útil para conferir tabelas e dados durante testes.

---

## Testes

```bash
./mvnw test
```

---

## Autoria

Projeto desenvolvido no contexto da disciplina de desenvolvimento web back-end (*Baozi Store* — caso de uso da atividade prática).
