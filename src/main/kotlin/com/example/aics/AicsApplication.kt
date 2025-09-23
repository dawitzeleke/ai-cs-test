package com.example.aics

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class AicsApplication

fun main(args: Array<String>) {
    runApplication<AicsApplication>(*args)
}
