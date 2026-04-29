FROM maven:3.9-eclipse-temurin-17-alpine AS build

WORKDIR /app

# Copy shared library first and install it
COPY ../pom.xml ../pom.xml
COPY ../src/main ../src/main
RUN cd .. && mvn clean install -DskipTests

# Copy service pom and source
COPY pom.xml .
COPY src ./src

# Build the service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.jar"]
