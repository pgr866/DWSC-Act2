FROM maven:3.9.15-eclipse-temurin-8-alpine AS build
WORKDIR /app
COPY . .
RUN idlj -fall -td ProductorConsumidor/src/main/java CorbaServer/Buffer.idl && \
    mvn -f ProductorConsumidor/pom.xml clean package -Dmaven.test.skip=true -Dhttps.protocols=TLSv1.2

FROM tomcat:9.0-jre8-alpine
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/ProductorConsumidor/target/*.war /usr/local/tomcat/webapps/ProductorConsumidor.war
EXPOSE 8080