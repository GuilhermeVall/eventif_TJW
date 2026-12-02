# Stage 1: Build da aplicacao Spring Boot com Maven e JDK 21
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copia primeiro o pom.xml para aproveitar cache de camadas das dependencias Maven
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o codigo-fonte e empacota o JAR executavel do Spring Boot
COPY src ./src
RUN mvn clean package -DskipTests -B && mv target/eventif-*.jar target/app.jar

# Stage 2: Runtime enxuto com JRE 21, timezone America/Fortaleza e usuario nao-root
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN apk add --no-cache tzdata && \
    addgroup -S eventif && adduser -S eventif -G eventif

ENV TZ=America/Fortaleza

COPY --from=build /app/target/app.jar app.jar
RUN chown eventif:eventif app.jar

USER eventif
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
