FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/campusconnect-1.0.0-SNAPSHOT.jar app.jar
RUN mkdir -p campus-data && chown -R 10001:10001 /app
USER 10001
ENV JAVA_TOOL_OPTIONS="-Xmx256m -XX:ActiveProcessorCount=2"
EXPOSE 10000
CMD ["sh","-c","exec java -jar app.jar --server.port=${PORT:-10000}"]
