FROM eclipse-temurin:25-jre
LABEL maintainer="心飞 <itxinfei@gmail.com>"
RUN echo "Asia/Shanghai" > /etc/timezone
ARG PACKAGE_PATH=./target/itxinfei-housekeeping-orders-dispatch.jar

ADD ${PACKAGE_PATH:-./} app.jar
EXPOSE 8080
EXPOSE 9999
ENTRYPOINT ["sh","-c","java  -jar $JAVA_OPTS app.jar"]