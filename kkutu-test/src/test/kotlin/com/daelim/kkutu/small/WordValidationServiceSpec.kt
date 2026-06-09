package com.daelim.kkutu.small

import com.daelim.kkutu.client.DictionaryClient
import com.daelim.kkutu.core.ValidationResult
import com.daelim.kkutu.repository.UsedWordRepository
import com.daelim.kkutu.service.WordValidationService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension

/**
 * [Small] 단어 검증 핵심 규칙 — KAN-31 게임 코어 규칙 및 데이터 유효성 검증
 * 검증 순서(빠른→느린): 끝글자 → 중복(SET) → 실존(사전 API)
 * 순수 Mockito 단위 테스트 (Spring 컨텍스트 없음, 외부 의존성은 @Mock).
 */
@ExtendWith(MockitoExtension::class)
class WordValidationServiceSpec {

	@Mock
	private lateinit var usedWordRepository: UsedWordRepository

	@Mock
	private lateinit var dictionaryClient: DictionaryClient

	@InjectMocks
	private lateinit var wordValidationService: WordValidationService

	private val roomCode = "A3F9"

	// ── 케이스 1: 끝글자 일치 + 미사용 + 사전 존재 → ACCEPTED ──
	@Test
	@DisplayName("끝글자로 시작하고 미사용이며 사전에 있는 단어는 ACCEPTED")
	fun `유효한 단어는 ACCEPTED`() {
		// Given
		given(usedWordRepository.isUsed(roomCode, "린스")).willReturn(false)
		given(dictionaryClient.exists("린스")).willReturn(true)

		// When
		val result = wordValidationService.validate(roomCode, "코틀린", "린스")

		// Then
		assertEquals(ValidationResult.ACCEPTED, result)
	}

	// ── 케이스 2: 끝글자 불일치 → WRONG_START (가장 빠른 검증에서 차단) ──
	@Test
	@DisplayName("직전 단어 끝글자로 시작하지 않으면 WRONG_START")
	fun `끝글자 불일치는 WRONG_START`() {
		// Given - "코틀린"의 끝글자 '린' != "사과"의 첫글자 '사'

		// When
		val result = wordValidationService.validate(roomCode, "코틀린", "사과")

		// Then
		assertEquals(ValidationResult.WRONG_START, result)
	}

	// ── 케이스 3: 사전에 없음 → NOT_IN_DICTIONARY ──
	@Test
	@DisplayName("사전에 존재하지 않으면 NOT_IN_DICTIONARY")
	fun `사전에 없는 단어는 NOT_IN_DICTIONARY`() {
		// Given
		given(usedWordRepository.isUsed(roomCode, "린ㅁㄴㅇ")).willReturn(false)
		given(dictionaryClient.exists("린ㅁㄴㅇ")).willReturn(false)

		// When
		val result = wordValidationService.validate(roomCode, "코틀린", "린ㅁㄴㅇ")

		// Then
		assertEquals(ValidationResult.NOT_IN_DICTIONARY, result)
	}

	// ── 케이스 4: 이미 사용됨 → DUPLICATED (실존 검사보다 먼저) ──
	@Test
	@DisplayName("이미 사용된 단어는 DUPLICATED (사전 검사 이전에 차단)")
	fun `중복 단어는 DUPLICATED`() {
		// Given
		given(usedWordRepository.isUsed(roomCode, "린스")).willReturn(true)

		// When
		val result = wordValidationService.validate(roomCode, "코틀린", "린스")

		// Then
		assertEquals(ValidationResult.DUPLICATED, result)
	}

	// ── 케이스 5: 첫 단어(lastWord=null)는 끝글자 검사 생략 → ACCEPTED ──
	@Test
	@DisplayName("첫 단어는 끝글자 검사 없이 미사용·사전 존재면 ACCEPTED")
	fun `첫 단어는 끝글자 검사를 생략한다`() {
		// Given
		given(usedWordRepository.isUsed(roomCode, "시작")).willReturn(false)
		given(dictionaryClient.exists("시작")).willReturn(true)

		// When
		val result = wordValidationService.validate(roomCode, null, "시작")

		// Then
		assertEquals(ValidationResult.ACCEPTED, result)
	}
}
