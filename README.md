# Space Cats Market · Лабораторна №3

Гілка `lab3` продовжує `lab2`. Каталог товарів використовує Spring Data JPA та PostgreSQL.
Міграції Liquibase в `src/main/resources/db/changelog/schema.sql` створюють нормалізовані таблиці, послідовність, індекси та обмеження унікальності.
`OrderRepository.bestsellers(since)` повертає JPQL-проєкцію проданих одиниць за товаром від заданої дати.

## Запуск і перевірка

З JDK 25 та запущеним Docker виконай

```sh
./gradlew clean check
docker compose up -d --wait
./gradlew bootRun
```

Каталог доступний за `GET http://localhost:8080/api/products`. Тест `PostgresCrudTest` перевіряє CRUD та обмеження на окремому PostgreSQL через Testcontainers. Звіт JaCoCo відкривається з `build/reports/coverage/index.html`. Для зупинки застосунку натисни Ctrl+C і виконай `docker compose down`.

## Feature Toggle · Spring AOP

Гілка `lab-feature-toggle` продовжує `lab3`. Перевір `GET /cats` (HTTP 200) і `GET /cats/products` (HTTP 503). Для протилежної конфігурації запусти `COSMO_CATS_ENABLED=false KITTY_PRODUCTS_ENABLED=true ./gradlew bootRun`. Тест `FeatureToggleTest` перевіряє обидва стани через Spring AOP.
