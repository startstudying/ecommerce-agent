# 多阶段构建：前端 Vue 应用
# Stage 1: 构建
FROM node:20-alpine AS builder
WORKDIR /build
COPY package.json package-lock.json* ./
RUN npm ci
COPY . .
RUN npm run build

# Stage 2: Nginx 静态资源
FROM nginx:alpine
COPY --from=builder /build/dist /usr/share/nginx/html
# nginx 配置通过 docker-compose volume 挂载
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=5s --retries=3 \
  CMD wget -q --spider http://localhost:80/ || exit 1
CMD ["nginx", "-g", "daemon off;"]
