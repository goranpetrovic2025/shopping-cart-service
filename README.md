# Microservice for managing customer shopping carts, items, and checkout processes.

## Build and run
mvn spring-boot:run   

./mvnw spring-boot:run
## Swagger UI
http://localhost:8090/swagger-ui/index.html

## Run all tests
mvn test

## Run specific test class
mvn test -Dtest=CartServiceImplTest

mvn test -Dtest=CartControllerIntegrationTest

mvn test -Dtest=CartRepositoryTest

## Run with coverage
mvn test jacoco:report
 