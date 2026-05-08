FROM gradle:8.7-jdk21 AS build
WORKDIR /app
COPY . .
RUN ./gradlew :frontend:jsBrowserDistribution --no-daemon
RUN find /app/frontend/build -name "index.html" | head -5

FROM nginx:alpine
COPY --from=build /app/frontend/build/dist/js/productionExecutable /usr/share/nginx/html
EXPOSE 80
