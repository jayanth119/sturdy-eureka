# build stage
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests package

# runtime stage
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
# create directory for file-based H2 database
RUN mkdir -p /data/h2db
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]





