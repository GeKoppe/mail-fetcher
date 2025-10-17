FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app
COPY /target/mail-fetcher-0.1.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]