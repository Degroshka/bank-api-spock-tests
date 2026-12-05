package org.example.api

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
}
