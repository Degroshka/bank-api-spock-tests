package org.example.api

import spock.lang.PendingFeature

class GetAccountSpec extends BaseApiSpec {
    def "TC-API-005: получение существующего счёта"() {
        given:
        def id = newAccount('Alice', 100)

        when:
        def response = AccountApi.get(id)
        def body = Json.parse(response)

        then:
        response.statusCode() == 200
        body.id == id
        body.owner == 'Alice'
        body.balance == 100

        and: 'ответ совпадает с записью в БД'
        def row = sql.firstRow('select owner, balance from accounts where id = ?', [id])
        row.owner == body.owner
        row.balance == body.balance
    }
    @PendingFeature(reason = "BUG-004: не возвращает 404 при запросе аккаунта с несуществующим id")
    def "TC-API-006: Счёта не существует"() {
        when:
        def response = AccountApi.get(999999)
        then:
        response.statusCode() == 404
        Json.parse(response).code == 'ACCOUNT_NOT_FOUND'
    }
    def "TC-API-007: Идентификатор не число"() {
        when:
        def response = AccountApi.get('abc')
        then:
        response.statusCode() == 400
        Json.parse(response).code == 'INVALID_REQUEST'
    }

}
