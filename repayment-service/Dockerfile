# tahap 1: bangun jar memakai Maven dan JDK 25
FROM maven:3.9-eclipse-temurin-25 AS build
# folder kerja di dalam container
WORKDIR /app
# salin daftar dependency dan kode program
COPY pom.xml .
COPY src ./src
# bangun file jar tanpa menjalankan test
RUN mvn -q -DskipTests package

# tahap 2: image kecil yang hanya untuk menjalankan
FROM eclipse-temurin:25-jre
WORKDIR /app
# ambil jar hasil tahap 1
COPY --from=build /app/target/*.jar app.jar
# perintah saat container dinyalakan
ENTRYPOINT ["java", "-jar", "app.jar"]
