FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 hospital
COPY --from=build /app/target/hospital-management-system-0.0.1-SNAPSHOT.jar app.jar
USER hospital
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
