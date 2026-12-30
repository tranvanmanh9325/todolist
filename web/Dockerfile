# syntax=docker/dockerfile:1
FROM --platform=$BUILDPLATFORM node:26-alpine AS source
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .

FROM source AS build
RUN npm run build

FROM nginxinc/nginx-unprivileged:1.31-alpine
# Base image tags lag behind Alpine security fixes.
USER root
RUN apk upgrade --no-cache
USER 101
ENV GOOGLE_CLIENT_ID="" TRUSTED_PROXY="127.0.0.1"
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s CMD wget -qO- http://127.0.0.1:8080/healthz || exit 1
