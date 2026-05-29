FROM node:22-alpine

WORKDIR /app

COPY package*.json ./
RUN npm ci --omit=dev

COPY db ./db
COPY public ./public
COPY src ./src

ENV NODE_ENV=production
ENV PORT=3008

EXPOSE 3008

CMD ["npm", "start"]
