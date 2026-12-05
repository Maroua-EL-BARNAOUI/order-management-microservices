FROM maven:3.9.12-eclipse-temurin-21@sha256:c3c9d3ac4ce8431a3995c0318b8d390f448e693dd4fabc16e9b68d2e1f3d7b46 AS build
WORKDIR /workspace
COPY . .
ENV MAVEN_OPTS="-Xmx384m -XX:ActiveProcessorCount=2"
RUN --mount=type=cache,id=order-management-maven,target=/root/.m2,sharing=locked \
    mvn -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre@sha256:6685f53f44eb3e4878625c6995e05384066e9d400df2eb18fcc7888740492ec7
WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/config-repo/ /app/config-repo/
COPY --from=build --chown=10001:10001 /workspace/config-service/target/*.jar /app/app.jar
USER 10001:10001
EXPOSE 8888
HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=12 \
  CMD curl -fsS --max-time 4 http://127.0.0.1:8888/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
