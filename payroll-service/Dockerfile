# Chạy "mvn clean package -DskipTests" ở thư mục gốc trước khi build image
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/*.jar app.jar
ENV TZ=Asia/Ho_Chi_Minh
ENTRYPOINT ["java", "-jar", "app.jar"]
