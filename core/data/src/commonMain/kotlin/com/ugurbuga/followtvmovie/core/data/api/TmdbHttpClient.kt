package com.ugurbuga.followtvmovie.core.data.api

import com.ugurbuga.inspecto.InspectoKtorLogging
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createTmdbHttpClient(): HttpClient = HttpClient {
    expectSuccess = true

    install(InspectoKtorLogging)

    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        })
    }

    install(HttpTimeout) {
        connectTimeoutMillis = 20_000
        socketTimeoutMillis = 120_000
        requestTimeoutMillis = 120_000
    }
}
