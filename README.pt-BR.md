<p align="right">
  <a href="README.md">Read in English 🇺🇸</a>
</p>

# Inventory API

API REST para gerenciamento de produtos e controle de estoque, desenvolvida com Java 21 e Spring Boot. Oferece operações CRUD de produtos, movimentação de estoque, consultas e cálculo do valor total do estoque.

## Tecnologias

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA e Hibernate
- PostgreSQL
- Jakarta Bean Validation
- Maven e Maven Wrapper
- JUnit 5, Mockito, MockMvc e Testcontainers
- OpenAPI 3 e Swagger UI

## Funcionalidades

- Cadastrar, consultar, atualizar e excluir produtos.
- Buscar produtos por nome ou preço.
- Identificar produtos sem estoque.
- Adicionar e remover unidades do estoque com validação de quantidade.
- Calcular o valor total do estoque com base nos preços e nas quantidades dos produtos.
- Validar os dados das requisições e separar os dados da API das entidades de persistência.

## Arquitetura

A aplicação segue uma arquitetura em camadas:

| Camada | Responsabilidade |
| --- | --- |
| Controller | Requisições e respostas HTTP e validação dos dados de entrada |
| Service | Regras de negócio e gerenciamento de transações |
| Repository | Acesso ao banco de dados utilizando Spring Data JPA |
| Entity | Modelo persistente de produto |
| DTO | Estruturas de dados de requisição e resposta |
| Mapper | Conversão entre entidades e DTOs |

## Como executar o projeto

### Pré-requisitos

- JDK 21 ou uma versão posterior compatível
- PostgreSQL em execução localmente ou em um servidor acessível
- Docker em execução, caso queira rodar os testes de integração

O Maven Wrapper está incluído no projeto, portanto não é necessário instalar o Maven globalmente.

### Configuração do banco de dados

Crie um banco de dados PostgreSQL chamado `inventory_db` e um usuário com permissões para acessá-lo e gerenciar as tabelas da aplicação.

Crie um arquivo de configuração local em `src/main/resources/application-local.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_db
spring.datasource.username=YOUR_DATABASE_USER
spring.datasource.password=YOUR_DATABASE_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

Ajuste o endereço e a porta de acordo com sua instalação do PostgreSQL. Essa configuração é destinada ao desenvolvimento local; não versione credenciais reais do banco de dados.

### Executar a aplicação

Na raiz do projeto, execute:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Por padrão, a API estará disponível em `http://localhost:8080`.

## Endpoints da API

| Método | Endpoint | Descrição |
| --- | --- | --- |
| GET | `/products` | Listar todos os produtos |
| GET | `/products/{id}` | Consultar um produto por ID |
| POST | `/products` | Cadastrar um novo produto |
| PUT | `/products/{id}` | Atualizar um produto existente |
| DELETE | `/products/{id}` | Excluir um produto |
| GET | `/products/search?name=Teclado` | Buscar produtos por nome |
| GET | `/products/price?minPrice=100` | Buscar produtos com preço superior ao valor informado |
| GET | `/products/out-of-stock` | Listar produtos sem estoque |
| GET | `/products/stock-value` | Calcular o valor total do estoque |
| PATCH | `/products/{id}/add-stock?quantity=5` | Adicionar unidades ao estoque |
| PATCH | `/products/{id}/remove-stock?quantity=5` | Remover unidades do estoque |

### Exemplo: cadastrar um produto

`POST /products`

```json
{
  "name": "Teclado",
  "description": "Teclado mecânico",
  "price": 149.90,
  "quantity": 10
}
```

Um cadastro bem-sucedido retorna o status HTTP `201 Created` e o produto salvo.

## Documentação da API

Com a aplicação em execução, acesse:

- [Swagger UI](http://localhost:8080/swagger-ui/index.html) — documentação interativa e exploração dos endpoints da API.
- [OpenAPI JSON](http://localhost:8080/v3/api-docs) — especificação da API em formato legível por máquina.

## Testes

A suíte de testes automatizados inclui:

- Testes unitários do Service com Mockito.
- Testes do Controller com MockMvc.
- Testes de integração com Spring Boot, MockMvc e uma instância real do PostgreSQL gerenciada pelo Testcontainers.

Os seis testes de integração abrangem conexão com o banco, cadastro e persistência de produto, consulta, atualização, exclusão e adição de estoque. Os testes de integração utilizam um banco temporário chamado `inventory_test`, separado do banco de desenvolvimento.

Com o Docker em execução, execute os testes:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd test
```

**Linux/macOS:**

```bash
./mvnw test
```

A última execução completa validada apresentou **35 testes, 0 falhas, 0 erros e 0 testes ignorados**.

## Autor

Felipe Barzilai
