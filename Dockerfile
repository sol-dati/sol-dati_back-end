# syntax=docker/dockerfile:1

ARG JAVA_VERSION=26
ARG MAVEN_VERSION=3.9.11
ARG SONAR_SCANNER_VERSION=8.3.1.16491

# JDK legacy per la build dei progetti analizzati (sonar.jdk.compilazione)
FROM eclipse-temurin:8-jdk AS jdk8
FROM eclipse-temurin:17-jdk AS jdk17

FROM eclipse-temurin:${JAVA_VERSION}-jdk AS base
ARG MAVEN_VERSION
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl unzip \
 && rm -rf /var/lib/apt/lists/* \
 && curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz \
    | tar -xz -C /opt \
 && ln -s /opt/apache-maven-${MAVEN_VERSION} /opt/maven
ENV MAVEN_HOME=/opt/maven \
    PATH=/opt/maven/bin:$PATH

FROM base AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B package

FROM base
ARG SONAR_SCANNER_VERSION

COPY --from=jdk8  /opt/java/openjdk /opt/jdk/8
COPY --from=jdk17 /opt/java/openjdk /opt/jdk/17

RUN curl -fsSL -o /tmp/scanner.zip \
      https://binaries.sonarsource.com/Distribution/sonar-scanner-cli/sonar-scanner-cli-${SONAR_SCANNER_VERSION}-linux-x64.zip \
 && unzip -q /tmp/scanner.zip -d /opt \
 && mv /opt/sonar-scanner-*-linux-x64 /opt/sonar-scanner \
 && rm /tmp/scanner.zip

# UID fisso, gruppo 0 scrivibile: compatibile con OpenShift
RUN useradd --uid 10001 --gid 0 --create-home --home-dir /home/app app \
 && mkdir -p /app /home/app/.m2 \
 && chmod -R g=u /app /home/app

WORKDIR /app
COPY --from=build --chown=10001:0 /build/target/SOL-DATI-*.jar app.jar

ENV TZ=Europe/Rome \
    HOME=/home/app \
    SONAR_SCANNER_HOME=/opt/sonar-scanner \
    SONAR_JDK_COMPILAZIONE=/opt/jdk/8,/opt/jdk/17 \
    LOGGING_FILE_NAME=

USER 10001
EXPOSE 9090
VOLUME /home/app/.m2

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50", "-jar", "/app/app.jar"]
