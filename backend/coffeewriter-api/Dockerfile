
# FROM eclipse-temurin:21-jre

# WORKDIR /app

# COPY build/libs/*.jar app.jar

# EXPOSE 8080

# ENTRYPOINT ["java", "-jar", "app.jar"]

## 멀티 스테이지 구조로 변경
FROM gradle:8.10-jdk21 AS build

WORKDIR /app

COPY . .

RUN gradle --no-daemon --max-workers=1 clean bootJar -x test

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
