package com.makers.princemaker.dto

import com.makers.princemaker.code.StatusCode
import com.makers.princemaker.entity.Prince
import com.makers.princemaker.type.PrinceLevel
import com.makers.princemaker.type.SkillType
import com.makers.princemaker.util.toBirthDayString

/**
 * @author Snow
 */
data class PrinceDetailDto(
    var princeLevel: PrinceLevel,
    var skillType: SkillType,
    var experienceYears: Int,
    var princeId: String,
    var name: String,
    var age: Int,
    var status: StatusCode,
    var birthDate: String,
)

fun Prince.toPrinceDetailDto() = PrinceDetailDto(
    princeLevel = this.princeLevel,
    skillType = this.skillType,
    experienceYears = this.experienceYears,
    princeId = this.princeId,
    name = this.name,
    age = this.age,
    status = this.status,
    birthDate = this.createdAt!!.toBirthDayString(),
)