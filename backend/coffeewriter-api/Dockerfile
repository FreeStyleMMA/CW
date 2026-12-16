# FROM eclipse-temurin:21-jre

# WORKDIR /app

# COPY build/libs/*.jar app.jar

# EXPOSE 8080

# ENTRYPOINT ["java", "-jar", "app.jar"]

### docker 직접 build 환경 변경
# Java 빌드 환경
FROM gradle:8.10-jdk21 AS build

# 작업 디렉터리
WORKDIR /app

# 소스코드 복사
COPY . .

# Spring 빌드
RUN gradle build -x test

# 실행 환경
FROM eclipse-temurin:21-jre

WORKDIR /app

# 빌드된 JAR 복사
COPY --from=build /app/build/libs/*.jar app.jar

# Spring 실행
ENTRYPOINT ["java", "-jar", "app.jar"]