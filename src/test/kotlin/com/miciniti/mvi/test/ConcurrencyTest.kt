package com.miciniti.mvi.test

import com.miciniti.mvi.binder.BinderEvent
import com.miciniti.mvi.binder.interfaces.BinderObserver
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class ConcurrencyTest {

    @Test
    fun testThreadCount() {
        val initialThreads = Thread.activeCount()
        
        val events = (1..100).map { BinderEvent<String>() }
        
        val finalThreads = Thread.activeCount()
        
        if (finalThreads > initialThreads + 5) {
            throw RuntimeException("Thread explosion detected! Threads: $initialThreads -> $finalThreads")
        }
        println("Thread count check passed: $initialThreads -> $finalThreads")
    }
    
    @Test
    fun testConcurrency() {
        val event = BinderEvent<String>()
        val latch = CountDownLatch(1000)
        val receivedCount = AtomicInteger(0)
        
        event.subscribe(object : BinderObserver<String> {
            override fun onEvent(event: String) {
                receivedCount.incrementAndGet()
                latch.countDown()
            }
        })
        
        val threads = (1..10).map { 
            Thread {
                repeat(100) {
                    event.produce("test")
                }
            }
        }
        
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        
        val success = latch.await(10, TimeUnit.SECONDS)
        if (!success || receivedCount.get() != 1000) {
             throw RuntimeException("Concurrency test failed. Received: ${receivedCount.get()}")
        }
        
        println("Concurrency test passed. Received 1000 events.")
    }
}
