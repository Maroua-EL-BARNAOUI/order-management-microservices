FROM node:24.15.0-bookworm-slim@sha256:4e6b70dd6cbfc88c8157ba19aa3d9f9cce6ba4703576d55459e45efcbc9c5f5d AS build
WORKDIR /workspace
COPY package.json package-lock.json ./
RUN --mount=type=cache,id=order-management-npm,target=/root/.npm npm ci --no-audit --no-fund
COPY . .
ENV NG_BUILD_MAX_WORKERS=2 NODE_OPTIONS=--max-old-space-size=640
RUN npm run build

FROM nginxinc/nginx-unprivileged:1.28-alpine@sha256:7377697a821c131a924a7105fafbe7414db4e9fcc77a6f08f776f33f141ec3f8
COPY --from=build /workspace/dist/order-management-frontend/browser/ /usr/share/nginx/html/
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
ENV PUBLIC_KEYCLOAK_URL=http://localhost:8180 NGINX_ENVSUBST_FILTER=^PUBLIC_KEYCLOAK_URL$
USER 101:101
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=4s --start-period=15s --retries=8 \
  CMD wget -q -O /dev/null http://127.0.0.1:8080/healthz || exit 1
