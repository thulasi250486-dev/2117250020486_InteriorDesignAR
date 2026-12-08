FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY src ./src

RUN mkdir -p out \
    && find src/main/java -name "*.java" > sources.txt \
    && javac -d out @sources.txt \
    && cp -r src/main/resources/* out/ \
    && rm sources.txt

EXPOSE 8080

CMD ["java", "-cp", "out", "com.arinterior.Main"]
