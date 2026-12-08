package com.example.application.data.seed

import com.example.application.domain.repository.AppBootstrap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

/** Ejecuta la carga inicial una sola vez; cualquier llamada a [awaitReady] espera su resultado. */
class DatabaseBootstrap(
    seeder: DatabaseSeeder,
    scope: CoroutineScope,
) : AppBootstrap {

    private val seeding: Deferred<Unit> = scope.async(start = CoroutineStart.LAZY) {
        seeder.seedIfNeeded()
    }

    override suspend fun awaitReady() {
        seeding.await()
    }
}
