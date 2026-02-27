* Rodar a aplicacao
1 - Certifique de ter Java 25 e Maven configurados, no terminal execute: mvn --version
2 - Construa a aplicacao: mvn package ou mvnw package
3 - Depois execute: java -jar renner-application/target/renner-application-1.0-SNAPSHOT.jar

* Links

A aplicacao ja sobe com: 
-> Cliente de id 101 "Fernando"
-> Client2 de id 102 "Maria"

-> Conta de id 101 para o cliente 101
-> Conta de id 102 para o cliente 102

-> Conta 101 tem uma transacao, de id 101 de 100, logo o saldo é 50
-> Conta 102 tem uma transacao, de id 102 de 150, logo o saldo é 30

Acesse as transacoes do cliente 1
GET http://127.0.0.1:8080/transactions/101

Acesse as transacoes do cliente 2
GET http://127.0.0.1:8080/transactions/102

Transferia dinheiro de uma conta para outra
POST http://127.0.0.1:8080/transactions/transfer

{
 "accountDestinationId": 1,
  "accountSourceId" : 2,
  "clientId" : 1,
  "value" : 10
}

Acessar o spring boot actuator

http://localhost:8080/actuator

Acessar o Swagger

http://localhost:8080/swagger-ui/index.html

Decisões de design e arquitetura adotadas

* Foi usado Arquitetura em Camadas (Layered Architecture)

Decisão: Separação em camadas:
Controller
Service
Repository
Domain/Model

Motivo:

Separação de responsabilidades (SRP – Single Responsibility Principle)
Facilidade de testes unitários
Manutenção simplificada
Código mais organizado

Persistência com JPA
Abstração do acesso ao banco
Redução de SQL manual
Integração nativa com Spring
Controle