FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY triage-service/pom.xml triage-service/pom.xml
COPY asistente-service/pom.xml asistente-service/pom.xml
COPY asistente-service/src asistente-service/src
RUN mvn -pl asistente-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/asistente-service/target/asistente-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
