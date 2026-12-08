package com.makers.princemaker.service

import com.makers.princemaker.code.PrinceMakerErrorCode.DUPLICATED_PRINCE_ID
import com.makers.princemaker.code.PrinceMakerErrorCode.LEVEL_AND_EXPERIENCE_YEARS_NOT_MATCH
import com.makers.princemaker.code.PrinceMakerErrorCode.NO_SUCH_PRINCE
import com.makers.princemaker.code.StatusCode.HEALTHY
import com.makers.princemaker.code.StatusCode.WOUNDED
import com.makers.princemaker.constant.PrinceMakerConstant.MAX_JUNIOR_EXPERIENCE_YEARS
import com.makers.princemaker.constant.PrinceMakerConstant.MIN_KING_EXPERIENCE_YEARS
import com.makers.princemaker.controller.CreatePrince
import com.makers.princemaker.controller.toCreatePrinceResponse
import com.makers.princemaker.dto.EditPrince
import com.makers.princemaker.dto.PrinceDetailDto
import com.makers.princemaker.dto.PrinceDto
import com.makers.princemaker.dto.toPrinceDetailDto
import com.makers.princemaker.entity.Prince
import com.makers.princemaker.entity.WoundedPrince
import com.makers.princemaker.exception.PrinceMakerException
import com.makers.princemaker.repository.PrinceRepository
import com.makers.princemaker.repository.WoundedPrinceRepository
import com.makers.princemaker.type.PrinceLevel.JUNIOR_PRINCE
import com.makers.princemaker.type.PrinceLevel.KING
import com.makers.princemaker.type.PrinceLevel.MIDDLE_PRINCE
import com.makers.princemaker.util.shouldNotTrue
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * @author Snow
 */
@Service
class PrinceMakerService(
    private val princeRepository: PrinceRepository,
    private val woundedPrinceRepository: WoundedPrinceRepository
) {
    @Transactional
    fun createPrince(request: CreatePrince.Request): CreatePrince.Response {
        validateCreatePrinceRequest(request)

        return Prince(
            null,
            request.princeLevel!!,
            request.skillType!!,
            HEALTHY,
            request.experienceYears!!,
            request.princeId!!,
            request.name!!,
            request.age!!,
            null, null
        ).also {
            princeRepository.save(it)
        }.toCreatePrinceResponse()
    }

    private fun validateCreatePrinceRequest(request: CreatePrince.Request) {
        (princeRepository.findByPrinceId(request.princeId!!) != null )
            .shouldNotTrue(DUPLICATED_PRINCE_ID)

        (request.princeLevel == KING
            && request.experienceYears!! < MIN_KING_EXPERIENCE_YEARS
        ).shouldNotTrue(LEVEL_AND_EXPERIENCE_YEARS_NOT_MATCH)

        (request.princeLevel == MIDDLE_PRINCE
            && (request.experienceYears!! > MIN_KING_EXPERIENCE_YEARS
                    || request.experienceYears < MAX_JUNIOR_EXPERIENCE_YEARS)
        ).shouldNotTrue(LEVEL_AND_EXPERIENCE_YEARS_NOT_MATCH)

        (request.princeLevel == JUNIOR_PRINCE
            && request.experienceYears!! > MAX_JUNIOR_EXPERIENCE_YEARS
        ).shouldNotTrue(LEVEL_AND_EXPERIENCE_YEARS_NOT_MATCH)
    }

    @get:Transactional
    val allPrince: List<PrinceDto>
        get() = princeRepository.findByStatusEquals(HEALTHY)
            .map { PrinceDto.fromEntity(it) }

    @Transactional
    fun getPrince(princeId: String): PrinceDetailDto {
        return princeRepository.findByPrinceId(princeId)?.toPrinceDetailDto()
            ?: throw PrinceMakerException(NO_SUCH_PRINCE)
    }

    @Transactional
    fun editPrince(
        princeId: String, request: EditPrince.Request
    ): PrinceDetailDto {
        val prince = princeRepository.findByPrinceId(princeId)
            ?: throw PrinceMakerException(NO_SUCH_PRINCE)

        prince.apply {
            princeLevel = request.princeLevel
            skillType = request.skillType
            experienceYears = request.experienceYears
            name = request.name
            age = request.age
        }

        return prince.toPrinceDetailDto()
    }

    @Transactional
    fun woundPrince(
        princeId: String
    ): PrinceDetailDto? {

        // 참고로 여기서 with를 사용하는 것은 굳이긴 하다. 학습 목적용 변환이다.
        return with(
            princeRepository.findByPrinceId(princeId)
                ?: throw PrinceMakerException(NO_SUCH_PRINCE)
        ) {
            this.status = WOUNDED

            WoundedPrince.builder()
                .princeId(this.princeId)
                .name(this.name)
                .build()
                .also {
                    woundedPrinceRepository.save(it)
                }

            this.toPrinceDetailDto()
        }
    }
}
