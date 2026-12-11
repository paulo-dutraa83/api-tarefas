FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre

WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/target/api-tarefas-0.0.1-SNAPSHOT.jar app.jar
USER 10001:10001

ENV SPRING_DATASOURCE_URL="jdbc:postgresql://postgres:5432/bd-tarefas"

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]