FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/*.jar app.jar

EXPOSE ${SERVER_PORT:-3101}

ENTRYPOINT ["java", "-jar", "app.jar"]
