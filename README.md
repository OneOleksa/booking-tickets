# Система бронювання квитків на хакатон

Java Web застосунок для бронювання квитків на університетські хакатони.

## Стек

- Java 21
- Apache Tomcat 11
- Jakarta Servlet API
- PostgreSQL
- JDBC
- JSP + HTML
- Lombok
- JUnit 5 + Mockito
- Maven

## Архітектура

Проєкт побудований за MVC:

- `controller` — servlet-контролери для login, register, events, buy, logout.
- `service` — бізнес-логіка та перевірки.
- `repository` — робота з PostgreSQL через JDBC.
- `model` — моделі `User`, `Event`, `Ticket`.
- `WEB-INF/views` — JSP-сторінки для HTML-відображення.
- `filter` — перевірка авторизації через session.

## Налаштування бази даних

Створіть базу даних PostgreSQL:

```sql
CREATE DATABASE booking_ticket;
```

Після цього в SQL Console виконайте:

```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    balance NUMERIC(10, 2) NOT NULL CHECK (balance >= 0)
);

CREATE TABLE events (
    id SERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    available_tickets INT NOT NULL CHECK (available_tickets >= 0)
);

CREATE TABLE tickets (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id),
    event_id INT NOT NULL REFERENCES events(id),
    purchase_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

Тестові дані:

```sql
INSERT INTO users (username, balance) VALUES
    ('student1', 100.00),
    ('student2', 40.00),
    ('student3', 10.00);

INSERT INTO events (title, price, available_tickets) VALUES
    ('Java Hackathon', 30.00, 3),
    ('AI Hackathon', 50.00, 2),
    ('Cybersecurity Hackathon', 20.00, 1);
```

## application.properties

Налаштування підключення знаходяться у файлі:

```text
src/main/resources/application.properties
```

Перед запуском вкажіть свій пароль PostgreSQL:

```properties
db.driver=org.postgresql.Driver
db.url=jdbc:postgresql://localhost:5432/booking_ticket
db.user=postgres
db.password=твій_пароль
```

Також значення можна передати через VM options:

```text
-Ddb.url=jdbc:postgresql://localhost:5432/booking_ticket
-Ddb.user=postgres
-Ddb.password=твій_пароль
```

## Запуск через IntelliJ IDEA

1. Відкрийте проєкт в IntelliJ IDEA.
2. Додайте Tomcat Server Local configuration.
3. У вкладці `Deployment` додайте artifact `booking-tickets:war exploded`.
4. Запустіть Tomcat.
5. Відкрийте URL, який покаже IntelliJ, наприклад:

```text
http://localhost:8080/booking_tickets_war_exploded/
```

## Реєстрація та вхід

- `/register` — створення нового користувача.
- `/login` — вхід за username.
- `/events` — список хакатонів і купівля квитків.

Новий користувач після реєстрації отримує стартовий баланс `100.00`.

## Купівля квитка

Критична логіка знаходиться в `PurchaseRepository`.

Покупка виконується через ручну JDBC-транзакцію:

- `connection.setAutoCommit(false)`
- перевірка та списання балансу через `UPDATE users ... balance >= ?`
- зменшення кількості квитків через `UPDATE events ... available_tickets > 0`
- створення запису в `tickets`
- `commit()`
- `rollback()` при помилці

Захист від одночасної купівлі останнього квитка зроблений через SQL-умову:

```sql
UPDATE events
SET available_tickets = available_tickets - 1
WHERE id = ? AND available_tickets > 0;
```

## Тести

Запуск тестів:

```bash
mvn test
```

Покриті сценарії:

- успішна купівля квитка;
- немає доступних квитків;
- недостатньо коштів;
- користувача не знайдено;
- хакатон не знайдено;
- реєстрація нового користувача;
- помилки валідації при реєстрації.
