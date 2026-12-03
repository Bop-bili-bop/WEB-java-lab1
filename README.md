# Space Cats Market

Продовження лабораторної №2 з гілки `lab2`. Послідовність Git-гілок: `lab2` → `lab3` → `lab-feature-toggle` → `lab4-kafka`. Кожна гілка містить завершений етап.

| Робота | Реалізація | Де перевірити |
|---|---|---|
| №3 · База даних | PostgreSQL, Liquibase, JPA та транзакції. Унікальний номер замовлення з `@NaturalId`, індекс назви товару й обмеження унікальності назви в категорії. | `src/main/resources/db/changelog/schema.sql`, пакети `domain`, `persistence`, тест `PostgresCrudTest` |
| №4.2 · Kafka | REST приймає замовлення. Продюсер надсилає подію Avro до топіка `order-placed`; споживач зберігає її в БД. | Пакет `orders`, схема `src/main/resources/avro/order-placed.avsc`, тест `OrderFlowTest` |
| Feature Toggle · Spring AOP | Аспект перевіряє прапорець перед виконанням методу з `@RequireFeature`. | Пакет `feature`, тест `FeatureToggleTest` |

## Запуск

Потрібні JDK 25, Docker і Docker Compose. З кореня проєкту виконай

```sh
docker compose up -d --wait
./gradlew bootRun
```

API працює на порту 8080, PostgreSQL на 5432, Kafka на 9092, Schema Registry на 8081. Після демонстрації зупини застосунок клавішами Ctrl+C та виконай `docker compose down`. Дані PostgreSQL зберігаються в іменованому томі.

## Демонстрація замовлення

```sh
curl -i http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerEmail":"pilot@example.com","catNames":["Luna","Orion"],"items":[{"productId":"prd-star-yarn","quantity":2}]}'
```

Після підтвердження від Kafka API повертає HTTP 202 і заголовок `Location: /orders/<uuid>`. Відкрий цей шлях на localhost:8080. Коли споживач завершить транзакцію, відповідь міститиме дві одиниці товару по 29.99, суму 59.98 та імена обох котів. Ціни для події бере каталог. Повторна доставка події з тим самим номером зберігає одне замовлення.

```sh
curl http://localhost:8080/orders/bestsellers
curl http://localhost:8081/subjects/order-placed-value/versions/latest
curl http://localhost:8080/api/products
```

## Дані

Таблиця `category` зберігає категорії, а `product` посилається на категорію через зовнішній ключ. Заголовок замовлення зберігається у `market_order`, позиції та імена котів — окремо в `order_line` й `order_cat`. Кожна позиція містить кількість і ціну на момент купівлі. Загальна сума обчислюється з позицій. Внутрішній ключ замовлення генерує `order_seq`, для зовнішніх запитів використовується UUID. Запит JPQL групує продані одиниці за товаром і сортує їх за кількістю. Параметр `since` дозволяє обмежити період.

## Перемикачі

За замовчуванням `GET /cats` повертає список котів, а `GET /cats/products` повертає HTTP 503. Щоб перевірити протилежну поведінку, зупини застосунок і перезапусти його з іншими значеннями.

```sh
COSMO_CATS_ENABLED=false KITTY_PRODUCTS_ENABLED=true ./gradlew bootRun
```

## Тести

```sh
./gradlew clean check bootJar
```

Docker має працювати. Тести самі піднімають PostgreSQL через Testcontainers та окремий Embedded Kafka. Для Kafka-тесту використано тестовий Schema Registry у пам’яті. Окремо сценарій замовлення перевірено із сервісами з Compose, включно з реєстрацією схеми.

Звіти після збірки: `build/reports/tests/test/index.html` і `build/reports/coverage/index.html`. Gradle перевіряє щонайменше 80% покриття рядків для всього застосунку.
