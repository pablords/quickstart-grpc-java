# Catalogo de Produtos gRPC - Visao Geral

Este documento resume a aplicacao gRPC criada com Spring Boot para demonstrar como microsservicos de um e-commerce podem compartilhar dados de produtos usando gRPC.

## Stack e dependencias

- Spring Boot 3.5 para bootstrap e gerenciamento de componentes.
- gRPC 1.65 (netty, stub, protobuf) para transporte binario e stubs.
- Protobuf 3.25 mais plugin `com.google.protobuf` para gerar codigo Java.
- javax.annotation-api para atender anotacoes usadas pelos stubs gerados.
- io.grpc:grpc-testing e io.grpc:grpc-inprocess para testes in-process.
- H2 mantido apenas como dependencia runtime opcional.

O arquivo `build.gradle` concentra as dependencias e o bloco `protobuf`, apontando o `protoc` e o plugin `protoc-gen-grpc-java`.

## Contrato Protobuf

`src/main/proto/product.proto` define `ProductCatalogService` com operacoes de leitura, listagem e criacao de produtos.

```proto
syntax = "proto3";

option java_multiple_files = true;
option java_package = "com.pablords.grpc.product";
option java_outer_classname = "ProductCatalogProto";

package product;

service ProductCatalogService {
  rpc GetProductById(GetProductRequest) returns (ProductResponse);
  rpc ListProducts(ListProductsRequest) returns (stream ProductResponse);
  rpc CreateProduct(CreateProductRequest) returns (ProductResponse);
}

message Product {
  string id = 1;
  string name = 2;
  string description = 3;
  double price = 4;
  int32 stock = 5;
}

message GetProductRequest { string id = 1; }
message ListProductsRequest {}

message CreateProductRequest { Product product = 1; }
message ProductResponse { Product product = 1; }
```

### Destaques

- `java_multiple_files` gera classes separadas para mensagens e service stubs.
- `ListProducts` mostra streaming server-side retornando varios `ProductResponse`.

## Geracao de stubs

`./gradlew build` executa `generateProto`, colocando as classes geradas em:

```
build/generated/source/proto/main/java
build/generated/source/proto/main/grpc
```

O plugin Gradle adiciona automaticamente essas pastas ao classpath.

## Servidor gRPC embarcado

- `GrpcServerProperties` expõe `grpc.server.port` (padrao 9090 em `application.properties`).
- `GrpcServerRunner` instancia `io.grpc.Server`, registra todos os `BindableService` do contexto e implementa `SmartLifecycle` para iniciar/parar junto com o Spring Boot.
- `GrpcApplication` habilita o binding das propriedades com `@EnableConfigurationProperties`.

## Dominios e mapper

Pacote `com.pablords.grpc.product.domain`:

- `ProductModel`: record imutavel que representa um produto.
- `ProductRepository`: armazenamento in-memory thread-safe com geracao de UUID.
- `ProductDataInitializer`: insere tres produtos de exemplo no startup.

`ProductGrpcMapper` converte entre `ProductModel` e as mensagens Protobuf, garantindo strings vazias quando necessario.

## Implementacao do servico

`ProductCatalogGrpcService` estende `ProductCatalogServiceGrpc.ProductCatalogServiceImplBase` e implementa:

- `getProductById`: valida o ID, consulta o repositorio e retorna `NOT_FOUND` se ausente.
- `listProducts`: envia cada produto pelo stream de resposta.
- `createProduct`: valida o payload, persiste e devolve o recurso criado.

Erros sao propagados com `io.grpc.Status` adequados (ex.: `INVALID_ARGUMENT`).

## Testes

`ProductCatalogGrpcServiceTest` sobe o servico em um servidor in-process e utiliza o stub blocking para validar:

- Consulta por ID com dados semeados.
- Criacao de produto com geracao de ID e persistencia in-memory.

Cada teste encerra servidor e canal para evitar vazamentos.

## Como executar

1. Gerar stubs e rodar testes:
   ```bash
   ./gradlew clean build
   ```
2. Subir o servidor gRPC com Spring Boot:
   ```bash
   ./gradlew bootRun
   ```
3. Consumir as operacoes via `grpcurl` em `localhost:9090`:
   ```bash
   # Listar produtos
   grpcurl -plaintext localhost:9090 product.ProductCatalogService/ListProducts

   # Buscar produto
   grpcurl -plaintext -d '{"id":"<ID>"}' localhost:9090 product.ProductCatalogService/GetProductById

   # Criar produto
   grpcurl -plaintext -d '{"product":{"name":"Desk Lamp","description":"LED lamp","price":89.9,"stock":15}}' \
     localhost:9090 product.ProductCatalogService/CreateProduct
   ```

## Proximos passos

- Migrar o repositorio in-memory para armazenamento persistente.
- Adicionar autenticacao e interceptors de observabilidade.
- Criar um cliente gRPC separado reutilizando os stubs gerados.
- Expandir testes cobrindo fluxos de erro e cenarios de streaming.
