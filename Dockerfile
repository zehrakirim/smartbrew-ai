FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app
COPY src ./src

RUN mkdir -p out/main out/test \
    && javac -d out/main $(find src/main/java -name "*.java") \
    && javac -cp out/main -d out/test src/test/java/edu/mdu/smartbrew/SmartBrewTestSuite.java

CMD ["java", "-cp", "out/main", "edu.mdu.smartbrew.ui.ConsoleApp", "--demo"]
