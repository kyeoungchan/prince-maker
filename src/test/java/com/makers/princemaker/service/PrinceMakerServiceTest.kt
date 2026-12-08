package com.makers.princemaker.service

import com.makers.princemaker.code.PrinceMakerErrorCode
import com.makers.princemaker.code.StatusCode
import com.makers.princemaker.code.StatusCode.HEALTHY
import com.makers.princemaker.constant.PrinceMakerConstant
import com.makers.princemaker.constant.PrinceMakerConstant.MAX_JUNIOR_EXPERIENCE_YEARS
import com.makers.princemaker.controller.CreatePrince
import com.makers.princemaker.dto.dummyCreatePrinceRequest
import com.makers.princemaker.entity.Prince
import com.makers.princemaker.entity.PrinceMock
import com.makers.princemaker.exception.PrinceMakerException
import com.makers.princemaker.repository.PrinceRepository
import com.makers.princemaker.repository.WoundedPrinceRepository
import com.makers.princemaker.type.PrinceLevel
import com.makers.princemaker.type.PrinceLevel.BABY_PRINCE
import com.makers.princemaker.type.PrinceLevel.JUNIOR_PRINCE
import com.makers.princemaker.type.PrinceLevel.MIDDLE_PRINCE
import com.makers.princemaker.type.SkillType
import com.makers.princemaker.type.SkillType.INTELLECTUAL
import com.makers.princemaker.type.SkillType.WARRIOR
import dummyPrince
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.function.Executable
import java.util.*

/**
 * @author Snow
 */
@ExtendWith(MockKExtension::class)
internal class PrinceMakerServiceTest {

    // lateinit으로 해줘야 not null로 되고, MockKExtention이 Mock을 주입한다.
    @RelaxedMockK
    lateinit var princeRepository: PrinceRepository

    @MockK
    lateinit var woundedPrinceRepository: WoundedPrinceRepository

    @InjectMockKs
    lateinit var princeMakerService: PrinceMakerService

    @Test
    fun princeTest() {
        //given
        val juniorPrince = dummyPrince(princeLevel = JUNIOR_PRINCE,
            skillType = INTELLECTUAL,
            experienceYears = MAX_JUNIOR_EXPERIENCE_YEARS,
        )
        every {
            princeRepository.findByPrinceId(any())
        } returns juniorPrince

        //whe
        val prince = princeMakerService.getPrince("princeId")

        //then
        assertEquals(JUNIOR_PRINCE, prince.getPrinceLevel())
        assertEquals(INTELLECTUAL, prince.getSkillType())
        assertEquals(MAX_JUNIOR_EXPERIENCE_YEARS, prince.getExperienceYears())
    }

    @Test
    fun createPrinceTest_success() {
        //given
        val request = dummyCreatePrinceRequest().copy(
            // copy: data class의 기능
            princeLevel = MIDDLE_PRINCE,
            skillType = INTELLECTUAL,
            experienceYears = 7
        )
        every {
            princeRepository.findByPrinceId(any())
        } returns null

        val slot = slot<Prince>()
        every { princeRepository.save(any()) } returns Prince(
            id = 0,
            princeLevel = BABY_PRINCE,
            skillType = WARRIOR,
            status = HEALTHY,
            experienceYears = 0,
            princeId = "",
            name = "",
            age = 0,
            createdAt = null,
            updatedAt = null
        )

        //when
        val response = princeMakerService.createPrince(request)

        //then
        verify(exactly = 1) { princeRepository.save(capture(slot)) }

        val savedPrince = slot.captured
        assertEquals(MIDDLE_PRINCE, savedPrince.princeLevel)
        assertEquals(INTELLECTUAL, savedPrince.skillType)
        assertEquals(7, savedPrince.experienceYears)

        assertEquals(MIDDLE_PRINCE, response!!.princeLevel)
        assertEquals(INTELLECTUAL, response.skillType)
        assertEquals(7, response.experienceYears)
    }

    @Test
    fun createPrinceTest_failed_with_duplicated() {
        //given
        val juniorPrince =
            PrinceMock.createPrince(
                JUNIOR_PRINCE,
                INTELLECTUAL,
                MAX_JUNIOR_EXPERIENCE_YEARS,
                "princeId"
            )
        val request = CreatePrince.Request(
            JUNIOR_PRINCE,
            INTELLECTUAL,
            3,
            "princeId",
            "name",
            28
        )

        every {
            princeRepository.findByPrinceId(any())
        } returns juniorPrince

        //when
        val exception = assertThrows(
                PrinceMakerException::class.java
        ) { princeMakerService.createPrince(request) }
        //then
        assertEquals(PrinceMakerErrorCode.DUPLICATED_PRINCE_ID, exception.getPrinceMakerErrorCode())
    }

    @Test
    fun createPrinceTest_failed_with_invalid_experience() {
        //given
        val request = CreatePrince.Request(
            PrinceLevel.KING,
            INTELLECTUAL,
            PrinceMakerConstant.MIN_KING_EXPERIENCE_YEARS - 3,
            "princeId",
            "name",
            28
        )
        every {
            princeRepository.findByPrinceId(any())
        } returns null

        //when
        val exception =
            assertThrows<PrinceMakerException>(
                PrinceMakerException::class.java,
                Executable { princeMakerService.createPrince(request) })
        //then
        assertEquals(
            PrinceMakerErrorCode.LEVEL_AND_EXPERIENCE_YEARS_NOT_MATCH,
            exception.getPrinceMakerErrorCode()
        )
    }
}
