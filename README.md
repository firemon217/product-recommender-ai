## Запуск сервиса
set -a
source .env
set +a

./mvnw spring-boot:run

curl -X POST http://localhost:8080/api/v1/recommendations \
  -H "Content-Type: application/json" \
  -d '{
    "productDescription": "Ноутбук для программирования и учёбы",
    "contextLevel": "basic | extended"
  }'