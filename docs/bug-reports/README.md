# Найденные дефекты

| ID | Название | Серьёзность | Приоритет | Статус | Тест-кейс |
|----|----------|-------------|-----------|--------|-----------|
| [BUG-001](BUG-001-withdraw-whole-balance-rejection.md) | `AccountService.withdraw` отклоняет снятие суммы, равной балансу, с 409 INSUFFICIENT_FUNDS | Major | Medium | Open | TC-API-022 |
| [BUG-002](BUG-002-transfer-to-same-account-increases-balance.md) | `POST /api/transfers` возвращает 200 вместо 400 SAME_ACCOUNT при переводе на тот же счёт, баланс счёта увеличивается | Critical | High | Open | TC-API-044 |
| [BUG-003](BUG-003-deposit-accepts-more-than-two.md) | `POST /api/accounts/{id}/deposit` возвращает 200 вместо 400 при сумме с более чем двумя знаками после запятой, баланс в ответе не совпадает с БД | Minor | Medium | Open | TC-API-012, TC-API-015 |
| [BUG-004](BUG-004-get-account-doesnt-check-if-account-exist.md) | `GET /api/accounts/{id}` возвращает 500 вместо 404 ACCOUNT_NOT_FOUND для несуществующего счёта | Minor | Low | Open | TC-API-006 |
Шаблон отчёта: [TEMPLATE.md](TEMPLATE.md). Имя файла: `BUG-N-краткое-описание.md`.
