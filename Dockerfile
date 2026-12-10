# SRR-22: container image for the Study Room Reservation API.
# Build stage: compile and package with the Maven Wrapper (tests run in CI, not here).
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q package -DskipTests

# Runtime stage: JRE only, non-root user.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system srr && useradd --system --gid srr --no-create-home srr
COPY --from=build /workspace/target/study-room-reservation-*.jar /app/app.jar
USER srr
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
