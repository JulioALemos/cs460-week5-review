FROM --platform=$BUILDPLATFORM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode -DskipTests package

FROM eclipse-temurin:21-jre-ubi9-minimal@sha256:e0934bc033d962fb9e15bd82893397c143f9f82e9ff44b5c6fefaa30e2d4af67

WORKDIR /app
COPY --from=build /workspace/target/explorecali-jpa-*.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
