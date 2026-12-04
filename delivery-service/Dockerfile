
# ==========================================
# BUILD STAGE
# ==========================================

FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Root pom
COPY pom.xml .

# Module pom files
COPY common-libs/pom.xml common-libs/pom.xml
COPY catalog-service/pom.xml catalog-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY delivery-service/pom.xml delivery-service/pom.xml

# Copy source code
COPY common-libs common-libs
COPY catalog-service catalog-service
COPY order-service order-service
COPY delivery-service delivery-service

# Build delivery-service and dependencies
RUN mvn -pl delivery-service -am clean package -DskipTests

# ==========================================
# RUNTIME STAGE
# ==========================================

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/delivery-service/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
