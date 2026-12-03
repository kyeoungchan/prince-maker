package com.makers.princemaker.dto

import com.makers.princemaker.entity.Prince
import com.makers.princemaker.type.PrinceLevel
import com.makers.princemaker.type.SkillType
import javax.validation.constraints.Min
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

/**
 * @author Snow
 * 처음 DTO를 코틀린으로 변환할 때는 다 nullable로 진행하는 것이 좋다.
 * 그리고 validation 어노테이션은 @field:를 붙여줘야한다.
 * 코틀린에서 소골호는 필드가 아니라 생성자의 개념이기 때문이다.
 */
class CreatePrince {
    data class Request(
        @field:NotNull
        val princeLevel: PrinceLevel? = null,
        @field:NotNull
        val skillType:  SkillType? = null,
        @field:NotNull @Min(0)
        val experienceYears: Int? = null,
        @field:NotNull
        @field:Size(min = 3, max = 50, message = "invalid princeId")
        val princeId: String? = null,
        @field:NotNull
        @field:Size(min = 2, max = 50, message = "invalid name")
        val name: String? = null,
        @field:NotNull
        @field:Min(18)
        val age: Int? = null
    ) {
    }

    class Response (
        val princeLevel: PrinceLevel? = null,
        val skillType: SkillType? = null,
        val experienceYears: Int? = null,
        val princeId: String? = null,
        val name: String? = null,
        val age: Int? = null,
    ){

        companion object {
            @JvmStatic
            fun fromEntity(prince: Prince): Response? {
                return Response(
                    princeLevel = prince.princeLevel,
                    skillType = prince.skillType,
                    experienceYears = prince.experienceYears,
                    princeId = prince.princeId,
                    name = prince.name,
                    age = prince.age,
                )
            }
        }
    }
}
