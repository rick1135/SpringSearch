# imagem oficial do Java 21
FROM eclipse-temurin:21-jre-alpine

# diretório de trabalho dentro do container
WORKDIR /app

# copia .jar que vamos gerar para dentro do container
COPY target/SpringSearch-0.0.1-SNAPSHOT.jar app.jar

# cria pasta onde o H2 vai salvar o arquivo do banco de dados (para não perdermos os dados)
RUN mkdir -p /app/data

# iniciar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]