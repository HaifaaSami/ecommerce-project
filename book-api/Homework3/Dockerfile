# المرحلة 1: بناء المشروع
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

# المرحلة 2: التشغيل
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/book-api-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
