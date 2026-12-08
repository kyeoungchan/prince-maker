package com.makers.princemaker.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun LocalDateTime.toBirthDayString(): String = this.format(
    DateTimeFormatter.ofPattern("yyyy-MM-dd 탄생")
)