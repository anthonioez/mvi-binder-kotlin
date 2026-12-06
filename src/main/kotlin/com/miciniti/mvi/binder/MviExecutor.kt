package com.miciniti.mvi.binder

import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

object MviExecutor {
    private var executor: ExecutorService = Executors.newCachedThreadPool()

    fun execute(command: () -> Unit) {
        if (!executor.isShutdown && !executor.isTerminated) {
            executor.execute(command)
        }
    }

    fun setExecutor(newExecutor: ExecutorService) {
        executor.shutdown()
        executor = newExecutor
    }
}
