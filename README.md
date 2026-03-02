# Tarot AI Service

Сервис для обработки запросов на гадание с использованием LLM. Получает сообщения из RabbitMQ, обращается к языковой модели и возвращает результат.

## Технологии

- Kotlin + Spring Boot 3.4
- JDK 21
- RabbitMQ (асинхронное взаимодействие)
- Spring Retry (повторные попытки)
- WebClient (для вызова LLM API)
- Gradle

## Локальный запуск

### Предварительные требования

- Docker и Docker Compose
- (Опционально) Java 21 и Gradle

### Запуск с Docker Compose

1. Получите API ключ для OpenAI (или другого провайдера) и укажите его в файле `.env`:  
   ```OPENAI_API_KEY=sk-...```  
  
2. Запустите сервисы:
   ```bash
   docker-compose up --build
   ```

3. Сервис будет доступен:
    - Actuator: http://localhost:8081/actuator/health
    - RabbitMQ Management: http://localhost:15672 (guest/guest)

### Проверка работы

1. Отправьте тестовое сообщение в очередь `ai.input` (можно через RabbitMQ Management UI или через Core-сервис).
   Пример сообщения:
   ```json
   {
     "uuid": "test-123",
     "spreadType": "THREE_CARDS",
     "question": "Что меня ждёт сегодня?",
     "cards": [
       {"cardId": 1, "name": "The Fool", "reversed": false},
       {"cardId": 2, "name": "The Magician", "reversed": true},
       {"cardId": 3, "name": "The High Priestess", "reversed": false}
     ]
   }
   ```

2. После обработки результат появится в очереди `ai.output`, а в случае ошибки — в `ai.error`.

## Конфигурация

Основные переменные окружения:

| Переменная          | Описание                               | По умолчанию                     |
|---------------------|----------------------------------------|----------------------------------|
| RABBITMQ_HOST       | Хост RabbitMQ                          | localhost                        |
| RABBITMQ_PORT       | Порт RabbitMQ                          | 5672                             |
| RABBITMQ_USER       | Пользователь RabbitMQ                  | guest                            |
| RABBITMQ_PASSWORD   | Пароль RabbitMQ                        | guest                            |
| LLM_PROVIDER        | Провайдер LLM (openai или др.)         | openai                           |
| LLM_API_URL         | URL API LLM                            | https://api.openai.com/v1/chat/completions |
| LLM_API_KEY         | API ключ                               | (обязателен)                     |
| LLM_MODEL           | Модель LLM                             | gpt-3.5-turbo                    |
| LLM_TIMEOUT         | Таймаут запроса                        | 120s                             |
| spring.retry.max-attempts | Количество попыток                 | 3                                |

## Структура проекта

```
src/main/kotlin/com/tarot/ai/
├── AiApplication.kt
├── config/               # Конфигурации (RabbitMQ, Retry)
├── listener/             # Слушатель очереди input
├── service/              # Бизнес-логика (LlmClient, Processing, Publisher)
├── message/              # Модели сообщений
├── dto/                  # DTO для карт
└── util/                 # Утилиты
```

## Тестирование

```bash
./gradlew test
```
