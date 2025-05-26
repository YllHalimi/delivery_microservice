FROM gradle:7.3.3-jdk17 AS gradlebuilder-clean
RUN mkdir /project
COPY . /project
WORKDIR /project
RUN ./gradlew clean bootJar -DskipTests


FROM azul/zulu-openjdk-alpine:17-jre
RUN mkdir /app
COPY --from=gradlebuilder-clean /project/build/libs/bayz-delivery-0.0.1-SNAPSHOT.jar /app/bayz-delivery-0.0.1-SNAPSHOT.jar
COPY --from=gradlebuilder-clean /project/build/resources/main/application-docker.yml /app/application.yml

WORKDIR /app
CMD ["java", "-jar", "bayz-delivery-0.0.1-SNAPSHOT.jar", "--spring.config.location=file:/app/application.yml"]

