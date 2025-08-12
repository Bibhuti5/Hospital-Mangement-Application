FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY monitoring-service/pom.xml monitoring-service/pom.xml
RUN mvn -q -DskipTests dependency:go-offline
COPY . .
RUN mvn -q -DskipTests -pl monitoring-service -am package

FROM eclipse-temurin:17-jre
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
WORKDIR /app
COPY --from=build /workspace/monitoring-service/target/monitoring-service-*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]