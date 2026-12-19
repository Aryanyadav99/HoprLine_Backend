# BusMate notification-service — kept for later Docker runs. R1 default is IntelliJ (see README).
# Stage 1: build with Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q
# Stage 2: run
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/notification-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8084
ENV JAVA_TOOL_OPTIONS="-Xmx384m"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
