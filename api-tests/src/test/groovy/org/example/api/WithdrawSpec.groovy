package org.example.api

import spock.lang.PendingFeature

import java.util.logging.Handler

class WithdrawSpec extends BaseApiSpec {
    def "TC-API-020: Снятие уменьшает баланс"(){
        given:
        def id = newAccount('Alice', 500)

        when:
        def response= AccountApi.withdraw(id,100)

        then:
        response.statusCode()==200
        Json.parse(response).balance==400

        and: 'Баланс в бд обновился'
        sql.firstRow('select balance from accounts where id=?',[id]).balance==400
    }
    def "TC-API-021: Снятие больше баланса"(){
        given:
        def id = newAccount('Alice', 500)

        when:
        def response= AccountApi.withdraw(id,600)

        then:
        response.statusCode()==409
        Json.parse(response).code=='INSUFFICIENT_FUNDS'

        and: 'Баланс в бд не изменился'
        sql.firstRow('select balance from accounts where id=?',[id]).balance==500
    }
    @PendingFeature(reason='BUG-001: отклоняет снятие суммы, равной балансу, с 409 INSUFFICIENT_FUNDS')
    def "TC-API-022: Снятие всего баланса"(){
        given:
        def id = newAccount('Alice', 500)

        when:
        def response= AccountApi.withdraw(id,500)

        then:
        response.statusCode()==200

        and: 'Баланс в бд изменился'
        sql.firstRow('select balance from accounts where id=?',[id]).balance==0
    }
    def "TC-API-023: Снятие с замороженного счёта"(){
        given:
        def prepare = AccountApi.create([owner: 'Alice', balance: 500])
        def prepAnswer = Json.parse(prepare)
        AccountApi.freeze(prepAnswer.id)

        when:
        def response= AccountApi.withdraw(prepAnswer.id,100)

        then:
        response.statusCode()==409
        Json.parse(response).code=='ACCOUNT_FROZEN'

        and: 'Баланс в бд не изменился'
        sql.firstRow('select balance from accounts where id=?',[prepAnswer.id]).balance==500
    }



}
