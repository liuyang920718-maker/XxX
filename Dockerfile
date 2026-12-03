FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
ARG MAVEN_MIRROR_URL=https://repo.maven.apache.org/maven2
RUN printf '<settings><mirrors><mirror><id>build-mirror</id><mirrorOf>*</mirrorOf><url>%s</url></mirror></mirrors></settings>' "$MAVEN_MIRROR_URL" > /tmp/settings.xml \
    && mvn -B -ntp -s /tmp/settings.xml package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/honor-records-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
