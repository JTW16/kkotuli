package com.daelim.kkutu.small

import com.daelim.kkutu.core.ValidationResult
import com.daelim.kkutu.repository.TurnRepository
import com.daelim.kkutu.repository.UsedWordRepository
import com.daelim.kkutu.service.GamePlayService
import com.daelim.kkutu.service.GameSessionService
import com.daelim.kkutu.service.WordValidationService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension

/**
 * [Small] 단어 제출 오케스트레이션 — KAN-16 끝말잇기 로직 / KAN-57 게임 이벤트
 * 검증 통과 시: 단어 기록 + 턴 이동. 거부/비차례 시: 부작용 없음.
 */
@ExtendWith(MockitoExtension::class)
class GamePlayServiceSpec {

	@Mock private lateinit var wordValidationService: WordValidationService
	@Mock private lateinit var gameSessionService: GameSessionService
	@Mock private lateinit var turnRepository: TurnRepository
	@Mock private lateinit var usedWordRepository: UsedWordRepository

	@InjectMocks
	private lateinit var gamePlayService: GamePlayService

	private val roomCode = "A3F9"

	// ── 케이스 1: 정상 제출 → 수락 + 기록 + 턴 이동 ──
	@Test
	@DisplayName("올바른 단어 제출 시 수락하고 단어를 기록한 뒤 다음 턴으로 넘긴다")
	fun `올바른 단어 제출은 수락되고 턴이 넘어간다`() {
		// Given - jinx 차례, 직전 단어 "코틀린", "린스" 제출
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")
		given(turnRepository.getLastWord(roomCode)).willReturn("코틀린")
		given(wordValidationService.validate(roomCode, "코틀린", "린스"))
			.willReturn(ValidationResult.ACCEPTED)
		given(gameSessionService.nextTurn(roomCode)).willReturn("user2")

		// When
		val result = gamePlayService.submitWord(roomCode, "jinx", "린스")

		// Then
		assertTrue(result.accepted)
		assertEquals(ValidationResult.ACCEPTED, result.reason)
		assertEquals("user2", result.nextPlayer)
		verify(usedWordRepository).add(roomCode, "린스")
		verify(turnRepository).setLastWord(roomCode, "린스")
		verify(gameSessionService).nextTurn(roomCode)
	}

	// ── 케이스 2: 현재 차례가 아니면 거부, 검증조차 안 함 ──
	@Test
	@DisplayName("현재 차례가 아닌 플레이어의 제출은 NOT_YOUR_TURN으로 거부된다")
	fun `차례가 아니면 거부된다`() {
		// Given - 차례는 jinx인데 user2가 제출
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")

		// When
		val result = gamePlayService.submitWord(roomCode, "user2", "린스")

		// Then
		assertFalse(result.accepted)
		assertEquals(ValidationResult.NOT_YOUR_TURN, result.reason)
		verify(wordValidationService, never()).validate(roomCode, "코틀린", "린스")
		verify(gameSessionService, never()).nextTurn(roomCode)
	}

	// ── 케이스 3: 검증 거부(중복) → 단어 미기록·턴 유지 ──
	@Test
	@DisplayName("검증에서 거부되면 단어를 기록하지 않고 턴도 넘기지 않는다")
	fun `검증 거부 시 부작용이 없다`() {
		// Given - jinx 차례, "린스"가 중복 단어
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")
		given(turnRepository.getLastWord(roomCode)).willReturn("코틀린")
		given(wordValidationService.validate(roomCode, "코틀린", "린스"))
			.willReturn(ValidationResult.DUPLICATED)

		// When
		val result = gamePlayService.submitWord(roomCode, "jinx", "린스")

		// Then
		assertFalse(result.accepted)
		assertEquals(ValidationResult.DUPLICATED, result.reason)
		verify(usedWordRepository, never()).add(roomCode, "린스")
		verify(gameSessionService, never()).nextTurn(roomCode)
	}
}
