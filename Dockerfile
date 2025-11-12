FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

ENV SPRING_PROFILES_ACTIVE=default \
    SERVER_PORT=8080 \
    SPRING_DATASOURCE_URL=jdbc:postgresql://product-db:5432/productdb \
    SPRING_DATASOURCE_USERNAME=postgres \
    SPRING_DATASOURCE_PASSWORD=0921 \
    EUREKA_URL=http://eureka-server:8761/eureka/ \
    RABBIT_HOST=rabbitmq \
    RABBIT_PORT=5672 \
    RABBIT_USER=guest \
    RABBIT_PASS=guest \
    SECURITY_JWT_SECRET=short_secret_key_32_chars_len!!!

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
