# =========================
# BUILD
# =========================
FROM node:24-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./

RUN npm ci

COPY . .

# Next.js resolves rewrites during build; localhost here would be this container.
ARG API_GATEWAY_URL=http://api-gateway:8888
ENV API_GATEWAY_URL=${API_GATEWAY_URL}

RUN npm run build


# =========================
# RUN
# =========================
FROM node:24-alpine

WORKDIR /app

ENV NODE_ENV=production
ENV PORT=3000
ENV HOSTNAME=0.0.0.0

COPY --from=build /app/public ./public
COPY --from=build /app/.next/standalone ./
COPY --from=build /app/.next/static ./.next/static

EXPOSE 3000

CMD ["node", "server.js"]
