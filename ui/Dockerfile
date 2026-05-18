# syntax=docker/dockerfile:1.7

FROM node:25-alpine AS build
WORKDIR /workspace

COPY package*.json ./
RUN --mount=type=cache,target=/root/.npm \
    for attempt in 1 2 3; do \
        npm ci \
            --no-audit \
            --maxsockets=3 \
            --fetch-retries=5 \
            --fetch-retry-factor=2 \
            --fetch-retry-mintimeout=20000 \
            --fetch-retry-maxtimeout=120000 \
        && break; \
        if [ "$attempt" = "3" ]; then exit 1; fi; \
        npm cache verify || true; \
        sleep $((attempt * 10)); \
    done

COPY . .
RUN npm run build

FROM nginx:1.29.4-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/dist /usr/share/nginx/html
EXPOSE 80
