FROM maven:3.9-eclipse-temurin-17 AS grpc-builder
WORKDIR /grpc-build


COPY coworking-grpc-service/pom.xml ./
COPY coworking-grpc-service/src ./src

RUN mvn clean install -DskipTests

FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY --from=grpc-builder /root/.m2 /root/.m2

COPY orchestrator-service/pom.xml ./

RUN mvn dependency:go-offline -B || true

COPY orchestrator-service/src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/orchestrator-service-*.jar app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]