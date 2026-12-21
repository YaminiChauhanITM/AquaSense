FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline
COPY src src
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN addgroup --system aquasense && adduser --system --ingroup aquasense aquasense
COPY --from=build /workspace/target/backend-0.0.1-SNAPSHOT.jar app.jar
USER aquasense
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
