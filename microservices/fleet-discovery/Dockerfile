FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/fleet.jar fleet.jar
ENV BIND_ADDRESS=0.0.0.0 PORT=8080
USER 10001:10001
ENTRYPOINT ["java","-jar","fleet.jar"]
