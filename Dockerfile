FROM eclipse-temurin:21-jre

WORKDIR /app
COPY target/moneymanagerapi-0.0.1.jar /app/moneymanagerapi.jar
EXPOSE 8090
ENTRYPOINT ["java","-jar","/app/moneymanagerapi.jar"]
