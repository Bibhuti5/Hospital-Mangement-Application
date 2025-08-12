FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY app-c-mongo-reader/pom.xml app-c-mongo-reader/pom.xml
RUN mvn -q -DskipTests dependency:go-offline
COPY . .
RUN mvn -q -DskipTests -pl app-c-mongo-reader -am package

FROM eclipse-temurin:17-jre
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
WORKDIR /app
COPY --from=build /workspace/app-c-mongo-reader/target/app-c-mongo-reader-*.jar app.jar
EXPOSE 8086
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]