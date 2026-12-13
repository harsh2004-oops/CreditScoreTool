# Build any service:  docker build --build-arg SERVICE=credit-scoring-service -t credit-scoring-service .
FROM maven:3.8.6-eclipse-temurin-11 AS build
ARG SERVICE
WORKDIR /app
COPY . .
RUN mvn -q -pl ${SERVICE} -am package -DskipTests

FROM eclipse-temurin:11-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /app/${SERVICE}/target/${SERVICE}-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
