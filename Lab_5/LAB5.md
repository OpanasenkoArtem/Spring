# Запуск
1. Встановити PostgreSQL та pgAdmin (або DBeaver), створити БД: `CREATE DATABASE tenderdb;`
2. Задати змінну DB_PASSWORD (типово `postgres`).
3. `./mvnw spring-boot:run`, далі http://localhost:8080/swagger-ui.html
Увага: schema.sql при кожному запуску перестворює таблиці.

# Перевірка транзакції (після свіжого запуску)
| Крок | Запит | Очікування |
|---|---|---|
| Помилка | POST /api/tenders/1/winner/3 | 404 (пропозиція 3 належить тендеру 2) |
| Відкат | GET /api/tenders/1 | статус досі ACTIVE |
| Успіх | POST /api/tenders/1/winner/1 | 204 |
| Результат | GET /api/tenders/1 | статус STOPPED |
| Повтор | POST /api/tenders/1/winner/2 | 409 |

У БД: `SELECT id, tender_id, winner FROM proposals;`
