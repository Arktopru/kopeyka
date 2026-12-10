# копейка

Учебно-показательный платёжный ledger: деньги как **журнал непостираемых проводок**,
а не как числовое поле «баланс». Проект небольшой, но каждый слой здесь — про
дисциплину обращения с деньгами: минорные единицы, append-only журнал,
двойная защита инвариантов (код + БД).

## Что можно посмотреть глазами

| Решение | Где смотреть |
|---|---|
| Деньги — `bigint` минорных единиц, никогда `double` | `V1__init.sql`, `LedgerEntry.amount` |
| Баланс выводится из журнала, а не хранится — нечему расходиться | `LedgerEntryRepository.balanceOf` |
| Append-only: ошибку правят контр-проводкой, CHECK `amount <> 0` в двух местах | `V1__init.sql`, `ZeroAmountException` |
| Миграции как код (Flyway), Hibernate только валидирует схему | `db/migration/`, `application.yml` |
| Тесты на живой Postgres через Testcontainers, а не in-memory игрушку | `LedgerFlowTest` |
| `txn_id` у каждой проводки — опора для дедупликации и сверок | `LedgerEntry.txnId` |

## Статус

Это **строится**, не «готовое детище». Честный список:

- [x] счета, журнал, вывод баланса, валидация
- [x] Flyway + Testcontainers + docker-compose
- [ ] **idempotency key**: повтор платежа не создаёт вторую проводку (главный фокус)
- [ ] машина состояний платёжного запроса + снимок ответа
- [ ] outbox: событие гарантированно доезжает до потребителя
- [ ] сверка (reconciliation): журнал vs внешний лог, отчёт о расхождениях
- [ ] CI (GitHub Actions), нагрузочный скрипт

## Запуск

```bash
docker compose up -d postgres   # Postgres 16 на 5433
./gradlew bootRun               # приложение на 8080
```

```bash
# завести счёт
curl -s -X POST localhost:8080/api/accounts \
  -H 'Content-Type: application/json' \
  -d '{"currency": "RUB", "title": "Основной"}'

# провести 1500.00 и списать 42.00 (минорные единицы — копейки)
curl -s -X POST localhost:8080/api/accounts/<id>/entries \
  -H 'Content-Type: application/json' \
  -d '{"amount": 150000, "txnId": "deposit-1", "description": "Пополнение"}'

# баланс
curl -s localhost:8080/api/accounts/<id>/balance
```

## Тесты

```bash
./gradlew test
```

Нужен Docker: тесты поднимают настоящий Postgres 16. Без Docker тесты скипаются
(`@Testcontainers(disabledWithoutDocker = true)`), сборка не падает.

## Зачем это всё

Пятнадцать лет в финтехе научили одному: в деньгах прощают всё, кроме
расхождения «отчёт» vs «факт». Поэтому баланс здесь — производная от журнала,
правок в журнале не бывает, а нулевых проводок не бывает вовсе. Дальше по
дорожной карте — идемпотентность и outbox, то есть «платёж принят один раз,
даже если клиент нажал кнопку дважды».
