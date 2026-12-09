package org.example.api

import spock.lang.PendingFeature

class DepositSpec extends BaseApiSpec {

    def "TC-API-010: пополнение увеличивает баланс"() {
        given:
        def id = newAccount('Alice', 500)

        when:
        def response = AccountApi.deposit(id, 200)

        then:
        response.statusCode() == 200
        Json.parse(response).balance == 700

        and: 'баланс в БД обновился'
        sql.firstRow('select balance from accounts where id = ?', [id]).balance == 700
    }
    def "TC-API-011: Сумма ноль или отрицательная"() {
        given:
        def id = newAccount('Alice', 100)

        when:
        def response = AccountApi.deposit(id, amount)

        then:
        response.statusCode() == 400
        Json.parse(response).code == 'VALIDATION_ERROR'

        where:
        amount << [0, -10]
    }
    @PendingFeature(reason = "BUG-003: возвращает 200 вместо 400 при сумме с более чем двумя знаками после запятой")
    def "TC-API-012: Больше двух знаков после запятой"() {
        given:
        def id = newAccount('Alice', 100)

        when:
        def response = AccountApi.deposit(id, 10.001)

        then:
        response.statusCode() == 400
        Json.parse(response).code == 'VALIDATION_ERROR'
    }
    def "TC-API-013: Пополнение замороженного счёта"() {
        given:
        def prepare = AccountApi.create([owner: 'Alice', balance: 500])
        def prepAnswer = Json.parse(prepare)
        AccountApi.freeze(prepAnswer.id)
        when:
        def response= AccountApi.deposit(prepAnswer.id, 50)
        then:
        response.statusCode() == 409
        Json.parse(response).code == 'ACCOUNT_FROZEN'
    }
    def "TC-API-014: Счёта не существует"() {
        when:
        def response= AccountApi.deposit(999999, 50)
        then:
        response.statusCode() == 404
        Json.parse(response).code == 'ACCOUNT_NOT_FOUND'
    }
    def "TC-API-015: Баланс в ответе совпадает с БД"() {
        given:
        def id = newAccount('Alice', 100)

        when:
        def response = AccountApi.deposit(id, 10.55)

        then:
        response.statusCode() == 200
        Json.parse(response).balance == 110.55

        and: 'баланс в БД обновился'
        sql.firstRow('select balance from accounts where id = ?', [id]).balance == 110.55
    }
}
