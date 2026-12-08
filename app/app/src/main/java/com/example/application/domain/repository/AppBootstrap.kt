package com.example.application.domain.repository

/** Tareas de arranque (por ejemplo, datos iniciales) que deben terminar antes de restaurar la sesión. */
interface AppBootstrap {
    /** Suspende hasta que el arranque termina; relanza el error si falló. */
    suspend fun awaitReady()
}
