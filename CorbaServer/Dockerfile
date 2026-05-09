FROM maven:3.9.15-eclipse-temurin-8-alpine AS build
WORKDIR /app
COPY . .
RUN idlj -fall -td CorbaServer/src/main/java CorbaServer/Buffer.idl && \
    mvn -f CorbaServer/pom.xml clean package -Dmaven.test.skip=true -Dhttps.protocols=TLSv1.2

FROM eclipse-temurin:8-jre-alpine
WORKDIR /app
COPY --from=build /app/CorbaServer/target/*.jar ./app.jar
EXPOSE 1050
ENTRYPOINT ["java", "-cp", "app.jar", "ual.dwsc.server.BufferServer", "-ORBInitialPort", "1050", "-ORBInitialHost", "orbd"]