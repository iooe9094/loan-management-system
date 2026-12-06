# ===== 1단계: 빌드 (Maven + JDK 21) =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# 의존성 먼저 받기: pom.xml이 그대로면 이 단계는 캐시를 재사용 (소스만 바뀌면 빌드가 빨라짐)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
# 테스트는 DB가 필요해서 이미지 빌드에서는 건너뜀 (테스트는 IDE·CI에서 실행)
RUN mvn -q -B package -DskipTests

# ===== 2단계: 실행 (JRE 21만, 빌드 도구·소스 제외) =====
FROM eclipse-temurin:21-jre

# 관리자(root)가 아닌 전용 사용자로 실행
RUN groupadd --system app && useradd --system --gid app --no-create-home app
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]