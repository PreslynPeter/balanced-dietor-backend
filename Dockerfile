# Stage 1: Build the Spring Boot JAR with Gradle
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

# Copy Gradle wrapper & build files first to leverage layer caching
COPY build.gradle* settings.gradle* ./
COPY gradle/ gradle/
COPY gradlew .
RUN chmod +x gradlew 2>/dev/null || true

# Download dependencies (uses wrapper if present, otherwise system gradle)
RUN if [ -f ./gradlew ]; then ./gradlew dependencies --no-daemon; else gradle dependencies --no-daemon; fi

# Copy source code and package the executable JAR
COPY src ./src
RUN if [ -f ./gradlew ]; then ./gradlew bootJar -x test --no-daemon; else gradle bootJar -x test --no-daemon; fi

# Stage 2: Run the JAR on a slim JRE image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Run as a non-root user for better container security
RUN addgroup -S spring && adduser -S spring -G spring

# Copy the bootJar output (skipping any *-plain.jar) to /app/app.jar
COPY --from=build /app/build/libs/*.jar /tmp/libs/
RUN cp "/tmp/libs/$(ls /tmp/libs | grep -v -- '-plain\.jar$' | head -n 1)" /app/app.jar \
    && rm -rf /tmp/libs \
    && chown spring:spring /app/app.jar

USER spring:spring

EXPOSE 8080
ENV SERVER_PORT=8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
