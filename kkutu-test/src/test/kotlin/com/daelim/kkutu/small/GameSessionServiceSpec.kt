package com.daelim.kkutu.small

import com.daelim.kkutu.core.dto.RankEntry
import com.daelim.kkutu.repository.ScoreRepository
import com.daelim.kkutu.repository.TurnRepository
import com.daelim.kkutu.service.GameSessionService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension

/**
 * [Small] 턴 순환 / 타임아웃 탈락 — KAN-32 실시간 게임 통신 및 턴/타이머 예외 처리
 * (실시간 통신=WebSocket 브로드캐스트는 별도 범위. 여기서는 턴/타이머 로직 검증)
 * 순수 Mockito 단위 테스트 — TurnRepository(Redis)는 @Mock.
 */
@ExtendWith(MockitoExtension::class)
class GameSessionServiceSpec {

	@Mock
	private lateinit var turnRepository: TurnRepository

	@Mock
	private lateinit var scoreRepository: ScoreRepository

	@InjectMocks
	private lateinit var gameSessionService: GameSessionService

	private val roomCode = "A3F9"
	private val players = listOf("jinx", "user2", "player3")

	// ── 케이스 1: 다음 턴으로 순서 이동 ──
	@Test
	@DisplayName("다음 생존 플레이어로 턴이 이동한다")
	fun `다음 턴으로 순서가 이동한다`() {
		// Given - 현재 jinx, 전원 생존
		given(turnRepository.getPlayers(roomCode)).willReturn(players)
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")
		given(turnRepository.getAlivePlayers(roomCode)).willReturn(players.toSet())

		// When
		val next = gameSessionService.nextTurn(roomCode)

		// Then
		assertEquals("user2", next)
		verify(turnRepository).setCurrentTurn(roomCode, "user2")
	}

	// ── 케이스 2: 마지막 플레이어 → 첫 번째로 순환 ──
	@Test
	@DisplayName("마지막 플레이어 이후 첫 번째 플레이어로 순환한다")
	fun `마지막 플레이어 이후 첫 번째로 순환한다`() {
		// Given
		given(turnRepository.getPlayers(roomCode)).willReturn(players)
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("player3")
		given(turnRepository.getAlivePlayers(roomCode)).willReturn(players.toSet())

		// When
		val next = gameSessionService.nextTurn(roomCode)

		// Then
		assertEquals("jinx", next)
	}

	// ── 케이스 3: 탈락한 플레이어는 건너뛴다 ──
	@Test
	@DisplayName("다음 차례가 탈락자면 건너뛰고 그 다음 생존자로 이동한다")
	fun `탈락한 플레이어는 건너뛴다`() {
		// Given - 현재 jinx, user2 탈락(생존: jinx, player3)
		given(turnRepository.getPlayers(roomCode)).willReturn(players)
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")
		given(turnRepository.getAlivePlayers(roomCode)).willReturn(setOf("jinx", "player3"))

		// When
		val next = gameSessionService.nextTurn(roomCode)

		// Then
		assertEquals("player3", next)
	}

	// ── 케이스 4: 시간 초과 → 현재 플레이어 탈락 후 다음 턴 ──
	@Test
	@DisplayName("현재 차례 플레이어가 시간 초과되면 탈락하고 다음 턴으로 넘어간다")
	fun `시간 초과 시 현재 플레이어가 탈락한다`() {
		// Given - 현재 jinx, 탈락 후 생존: user2, player3
		given(turnRepository.getPlayers(roomCode)).willReturn(players)
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")
		given(turnRepository.getAlivePlayers(roomCode)).willReturn(setOf("user2", "player3"))

		// When
		val result = gameSessionService.timeoutTurn(roomCode, "jinx")

		// Then
		assertTrue(result.eliminated)
		assertEquals("jinx", result.eliminatedPlayer)
		assertEquals("user2", result.nextPlayer)
		verify(turnRepository).eliminate(roomCode, "jinx")
		verify(turnRepository).setCurrentTurn(roomCode, "user2")
	}

	// ── 케이스 5: 현재 차례가 아닌 사용자의 타임아웃 요청은 무시 (예외 처리) ──
	@Test
	@DisplayName("현재 차례가 아닌 플레이어의 타임아웃 요청은 무시된다")
	fun `현재 차례가 아닌 타임아웃 요청은 무시된다`() {
		// Given - 현재 차례는 jinx인데 user2의 타임아웃 요청이 들어옴
		given(turnRepository.getCurrentTurn(roomCode)).willReturn("jinx")

		// When
		val result = gameSessionService.timeoutTurn(roomCode, "user2")

		// Then
		assertFalse(result.eliminated)
		assertEquals("jinx", result.nextPlayer) // 차례 유지
	}

	// ── 케이스 6: 결과 랭킹 — 점수 내림차순 집계 (KAN-33) ──
	@Test
	@DisplayName("최종 순위를 점수 내림차순으로 집계한다")
	fun `결과를 점수 내림차순으로 집계한다`() {
		// Given - 입력 순서는 무작위
		given(scoreRepository.getScores(roomCode)).willReturn(
			mapOf("user2" to 350, "jinx" to 480, "player3" to 150)
		)

		// When
		val ranking = gameSessionService.getRanking(roomCode)

		// Then
		assertEquals(
			listOf(
				RankEntry(1, "jinx", 480),
				RankEntry(2, "user2", 350),
				RankEntry(3, "player3", 150),
			),
			ranking,
		)
	}

	// ── 케이스 7: 나가기 시 점수 초기화 (KAN-33) ──
	@Test
	@DisplayName("나가기 시 점수를 초기화한다")
	fun `나가기 시 점수를 초기화한다`() {
		// When
		gameSessionService.resetResult(roomCode)

		// Then
		verify(scoreRepository).clear(roomCode)
	}
}
