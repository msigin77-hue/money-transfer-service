# Money Transfer Service

**REST-сервис для переводов между банковскими картами**  
Разработан для компании Netology в рамках учебного проекта.

---

## Описание

Сервис предоставляет REST API для перевода денег между банковскими картами.  
Все операции логируются в файл с указанием даты, времени, карт, суммы, комиссии и результата.

**Ключевые возможности:**
- Перевод денег с карты на карту
- Подтверждение операции по коду
- Валидация данных карты (номер, срок, CVV)
- Расчет комиссии (1% от суммы перевода)
- Логирование всех операций
- Обработка ошибок с понятными сообщениями

---

## Технологии

- **Java 17**
- **Spring Boot 3.1.5**
- **Gradle** – сборка проекта
- **Docker & Docker Compose** – контейнеризация
- **JUnit 5, Mockito** – юнит-тестирование
- **Testcontainers** – интеграционные тесты
- **Logback** – логирование

---

## Структура проекта
```
money-transfer-service/
├── src/
│ ├── main/
│ │ ├── java/ru/netology/
│ │ │ ├── MoneyTransferApplication.java
│ │ │ ├── controller/
│ │ │ │ └── TransferController.java
│ │ │ ├── service/
│ │ │ │ ├── TransferService.java
│ │ │ │ └── TransferServiceImpl.java
│ │ │ ├── repository/
│ │ │ │ └── TransferRepository.java
│ │ │ ├── model/
│ │ │ │ ├── TransferRequest.java
│ │ │ │ ├── ConfirmRequest.java
│ │ │ │ ├── OperationResponse.java
│ │ │ │ ├── ErrorResponse.java
│ │ │ │ └── Card.java
│ │ │ ├── exception/
│ │ │ │ ├── ErrorConfirmationException.java
│ │ │ │ ├── ErrorInputDataException.java
│ │ │ │ ├── ErrorTransferException.java
│ │ │ │ └── GlobalExceptionHandler.java
│ │ │ ├── logger/
│ │ │ │ └── TransferLogger.java
│ │ │ └── config/
│ │ │ └── AppConfig.java
│ │ └── resources/
│ │ ├── application.properties
│ │ └── logback-spring.xml
│ └── test/
│ └── java/ru/netology/
│ ├── controller/
│ ├── service/
│ ├── repository/
│ ├── exception/
│ ├── logger/
│ └── integration/
├── Dockerfile
├── docker-compose.yml
├── build.gradle
├── settings.gradle
├── README.md
└── .gitignore
 ```

---

## Запуск и установка

### Требования

- Java 17
- Docker & Docker Compose (опционально)
- Gradle (можно использовать встроенный wrapper)

### Локальный запуск

```bash
# Клонирование репозитория
git clone  git@github.com:msigin77-hue/money-transfer-service.git

# Сборка проекта
./gradlew clean build

# Создание директории для логов
mkdir -p logs

# Запуск приложения
./gradlew bootRun

---
Сервис будет доступен по адресу: http://localhost:8080

```
# Сборка Docker-образа
docker build -t money-transfer-service .

# Запуск контейнера
docker run -p 8080:8080 -v $(pwd)/logs:/app/logs money-transfer-service

# Запуск чрез Docker Compose
docker-compose up --build

# API Endpoints
POST /transfer
Создание запроса на перевод.

```
Request body:
{
"cardFromNumber": "1234567890123456",
"cardFromValidTill": "12/25",
"cardFromCVV": "123",
"cardToNumber": "6543210987654321",
"amount": {
"value": 10000,
"currency": "RUB"
}
}

Успешный ответ (200 OK):

{
  "operationId": "550e8400-e29b-41d4-a716-446655440000"
}
```

POST /transfer/confirmOperation
Подтверждение перевода с проверочным кодом.

```
Request body:

{
"operationId": "550e8400-e29b-41d4-a716-446655440000",
"code": "0000"
}
Успешный ответ (200 OK):

{
"operationId": "550e8400-e29b-41d4-a716-446655440000"
}
```

# Примеры запросов

```
1. Успешный перевод

curl -X POST http://localhost:8080/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "cardFromNumber": "1234567890123456",
    "cardFromValidTill": "12/25",
    "cardFromCVV": "123",
    "cardToNumber": "6543210987654321",
    "amount": {
      "value": 5000,
      "currency": "RUB"
    }
  }'
```

```
2. Подтверждение операции

curl -X POST http://localhost:8080/transfer/confirmOperation \
  -H "Content-Type: application/json" \
  -d '{
    "operationId": "550e8400-e29b-41d4-a716-446655440000",
    "code": "0000"
  }'
```

