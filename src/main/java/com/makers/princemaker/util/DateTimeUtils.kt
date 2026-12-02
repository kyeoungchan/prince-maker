package com.makers.princemaker.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// 코틀린은 롬복이 적용 X
object DateTimeUtils {

    // Java에서 static하게 호출해주기 위한 어노테이션
    @JvmStatic
    fun getLocalDateTimeString(localDateTime: LocalDateTime): String {
        return localDateTime.format(
            DateTimeFormatter
                .ofPattern("yyyy-MM-dd 탄생")
        )
    }
}
