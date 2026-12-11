# Сборка статики клиента (Vite) → раздача через Caddy + прокси на бекенд

FROM node:24-alpine AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ .
# Контейнер всегда работает в режиме same-origin (страница и API за одним Caddy)
ARG VITE_BACKEND_HOST=same-origin
ENV VITE_BACKEND_HOST=${VITE_BACKEND_HOST}
RUN npm run build

FROM caddy:2.11-alpine
COPY docker/Caddyfile /etc/caddy/Caddyfile
COPY --from=frontend /app/dist /srv
