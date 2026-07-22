FROM node:20-alpine AS build
#定义docker容器内的工作目录为/app目录
WORKDIR /app
#复制当前目录下的package.json和package-lock.json到工作目录中
COPY package*.json ./
#设置npm的源为淘宝源，并安装依赖包
RUN npm config set registry https://registry.npmmirror.com && npm install
#容器内执行时安装依赖包
RUN npm install
#复制当前/i-ai-code-helper-front目录下的所有文件到容器内的工作目录/app下
COPY . .
#容器工作目录下内行时构建项目，此时会得到一个/app/dist目录，里面是构建好的前端静态文件
RUN npm run build

FROM nginx:stable-alpine AS production-stage
#从build阶段的容器中，复制/app/dist目录下的所有文件到nginx网页根目录/nginx/html下
COPY --from=build /app/dist /usr/share/nginx/html
#复制当前目录下的nginx.conf文件为容器内/etc/nginx/conf.d/default.conf文件
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 9001

CMD ["nginx", "-g", "daemon off;"]