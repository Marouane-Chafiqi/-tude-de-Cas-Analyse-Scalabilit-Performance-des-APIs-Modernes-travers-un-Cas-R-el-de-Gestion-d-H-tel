FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -q -DskipTests package
FROM eclipse-temurin:21-jre
COPY --from=build /app/target/api-1.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
