FROM ghcr.io/graalvm/native-image-community:21

MAINTAINER tiaoopi

RUN mkdir -p /tiaoopi/i-ai-code-helper/logs \
    /tiaoopi/i-ai-code-helper/temp \
    /tiaoopi/i-ai-code-helper/docs

#docker里面的工作目录
WORKDIR 的

ENV SERVER_PORT=9301
ENV LANG C.UTF-8
ENV LC_ALL C.UTF-8
ENV RAG_DOCS_PATH=/tiaoopi/i-ai-code-helper/docs/

#EXPOSE的端口必须和“docker run -p 宿主机端口:容器端口”的“容器端口”一致，否则无法访问
EXPOSE ${SERVER_PORT}

#生成镜像时，把mvn生成的target目录下的jar包添加为docker中工作目录下的/tiaoopi/i-ai-code-helper/app.jar，
#把/resources/docs/目录的所有文件添加到docker中工作目录下的/tiaoopi/i-ai-code-helper/docs/目录
ADD target/i-ai-code-helper-0.0.1.jar ./app.jar
ADD ./src/main/resources/docs/ ./docs/

ENTRYPOINT ["java", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-Dserver.port=${SERVER_PORT}", \
            "-jar", "app.jar"]
