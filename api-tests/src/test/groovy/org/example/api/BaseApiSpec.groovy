package org.example.api

import groovy.sql.Sql
import spock.lang.Shared
import spock.lang.Specification

abstract class BaseApiSpec extends Specification {

    @Shared
    Sql sql

    long idBeforeTest

    def setupSpec() {
        sql = Db.connect()
    }

    def cleanupSpec() {
        sql?.close()
    }

    def setup() {
        idBeforeTest = sql.firstRow('select coalesce(max(id), 0) as max_id from accounts').max_id as long
    }

    def cleanup() {
        if (!Boolean.getBoolean('keepData')) {
            int deleted = sql.executeUpdate('delete from accounts where id > ?', [idBeforeTest])
            println "cleanup: удалено строк = ${deleted}, idBeforeTest = ${idBeforeTest}"
        }
    }

    /** Создаёт счёт через API и возвращает его id. Для подготовки данных, а не для проверки создания. */
    protected Long newAccount(String owner = 'Alice', def balance = 500) {
        def response = AccountApi.create([owner: owner, balance: balance])
        assert response.statusCode() == 201
        Json.parse(response).id as Long
    }
}
