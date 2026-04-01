# Microsserviços com Java + Spring Cloud + Feign

Projeto completo desenvolvido durante o curso **"Microsserviços com Java + Spring Cloud + Feign"** da plataforma [DestinoDev](https://destinodev.com.br).

## Visão Geral da Arquitetura

```
                    ┌─────────────────┐
                    │   API Gateway   │  :8080
                    │  (JWT + LB +    │
                    │  Circuit Breaker│
                    └────────┬────────┘
                             │
              ┌──────────────┴──────────────┐
              │                             │
    ┌─────────▼─────────┐       ┌───────────▼────────┐
    │  Produto Service  │       │  Pedido Service    │
    │     :8081         │◄──────│     :8082          │
    │  (PostgreSQL)     │ Feign │  (PostgreSQL)      │
    └───────────────────┘       └────────────────────┘
              │                             │
              └──────────────┬──────────────┘
                             │
                    ┌────────▼────────┐
                    │  Eureka Server  │  :8761
                    │ (Service Disc.) │
                    └─────────────────┘
                             │
                    ┌────────▼────────┐
                    │     Zipkin      │  :9411
                    │  (Tracing)      │
                    └─────────────────┘
```

## Módulos do Projeto

| Módulo | Porta | Descrição |
|--------|-------|-----------|
| `eureka-server` | 8761 | Service Registry e Discovery |
| `api-gateway` | 8080 | Roteamento, autenticação JWT e rate limiting |
| `produto-service` | 8081 | CRUD de produtos com controle de estoque |
| `pedido-service` | 8082 | Gestão de pedidos com Feign Client e Resilience4j |

## Tecnologias Utilizadas

- **Java 17** + **Spring Boot 3.2**
- **Spring Cloud 2023.0** (Eureka, Gateway, OpenFeign)
- **Resilience4j** (Circuit Breaker, Retry, Rate Limiter)
- **Micrometer + Zipkin** (Tracing distribuído)
- **PostgreSQL** (banco de dados)
- **Docker + Docker Compose**

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker e Docker Compose

## Executando com Docker Compose

```bash
# Clone o repositório
git clone <url-do-repositorio>
cd microsservicos-java-spring-cloud-feign

# Configure as variáveis de ambiente
cp .env.example .env
# Edite .env com suas configurações

# Suba todos os serviços
docker-compose up -d

# Acompanhe os logs
docker-compose logs -f
```

### Ordem de Inicialização

Os serviços sobem na seguinte ordem automática via `depends_on`:
1. PostgreSQL (produto e pedido)
2. Zipkin
3. Eureka Server
4. API Gateway
5. Produto Service e Pedido Service

## Executando Localmente (sem Docker)

```bash
# 1. Inicie o PostgreSQL localmente (ou via Docker)
docker run -d -p 5432:5432 -e POSTGRES_PASSWORD=postgres postgres:15

# 2. Inicie o Eureka Server
cd eureka-server && mvn spring-boot:run

# 3. Inicie o API Gateway
cd api-gateway && mvn spring-boot:run

# 4. Inicie os microsserviços (em terminais separados)
cd produto-service && mvn spring-boot:run
cd pedido-service && mvn spring-boot:run
```

## Endpoints Principais

### Via API Gateway (porta 8080)

#### Produtos
```
GET    /api/produtos          - Listar todos os produtos
GET    /api/produtos/{id}     - Buscar produto por ID
POST   /api/produtos          - Criar produto
PUT    /api/produtos/{id}     - Atualizar produto
DELETE /api/produtos/{id}     - Deletar produto
```

#### Pedidos
```
GET    /api/pedidos           - Listar pedidos
GET    /api/pedidos/{id}      - Buscar pedido por ID
POST   /api/pedidos           - Criar pedido (reserva estoque via Feign)
PATCH  /api/pedidos/{id}/cancelar - Cancelar pedido
```

### Observabilidade

| Serviço | URL |
|---------|-----|
| Eureka Dashboard | http://localhost:8761 |
| Zipkin UI | http://localhost:9411 |
| Gateway Health | http://localhost:8080/actuator/health |
| Produto Health | http://localhost:8081/actuator/health |
| Pedido Health | http://localhost:8082/actuator/health |
| Circuit Breakers | http://localhost:8082/actuator/circuitbreakers |

## Exemplo de Uso

### Criar um produto
```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Notebook Dell XPS",
    "descricao": "Notebook 15 polegadas, 16GB RAM",
    "preco": 8999.90,
    "estoque": 50
  }'
```

### Criar um pedido
```bash
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": "user-123",
    "itens": [
      {
        "produtoId": 1,
        "nomeProduto": "Notebook Dell XPS",
        "quantidade": 1,
        "precoUnitario": 8999.90
      }
    ]
  }'
```

## Circuit Breaker em Ação

O `pedido-service` usa Resilience4j para proteger as chamadas ao `produto-service`:

- **Circuit Breaker**: Abre após 50% de falhas em 10 chamadas
- **Retry**: 3 tentativas com backoff exponencial (1s, 2s, 4s)
- **Fallback**: Pedido salvo como `PENDENTE` quando o circuito está aberto

Para simular uma falha, pare o `produto-service` e tente criar um pedido.

## Estrutura de Arquivos

```
microsservicos-java-spring-cloud-feign/
├── eureka-server/
│   └── src/main/java/com/destinodev/eureka/
│       └── EurekaServerApplication.java
├── api-gateway/
│   └── src/main/java/com/destinodev/gateway/
│       └── filter/JwtAuthenticationFilter.java
├── produto-service/
│   └── src/main/java/com/destinodev/produto/
│       ├── Produto.java
│       ├── ProdutoController.java
│       ├── ProdutoService.java
│       └── ProdutoRepository.java
├── pedido-service/
│   └── src/main/java/com/destinodev/pedido/
│       ├── Pedido.java, ItemPedido.java
│       ├── PedidoController.java, PedidoService.java
│       ├── PedidoRepository.java
│       └── feign/
│           ├── ProdutoClient.java
│           └── ProdutoClientFallback.java
├── docker-compose.yml
├── pom.xml
└── .env.example
```

## Sobre o Curso

Este projeto foi desenvolvido como parte do curso **Microsserviços com Java + Spring Cloud + Feign** disponível na plataforma DestinoDev. O curso cobre desde os fundamentos teóricos de microsserviços até a implementação prática de um sistema distribuído completo com Java e Spring Cloud.

**Acesse o curso gratuito em:** https://destinodev.com.br
