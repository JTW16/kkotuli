package com.daelim.kkutu.large

import com.daelim.kkutu.controller.GameController
import com.daelim.kkutu.core.ValidationResult
import com.daelim.kkutu.core.dto.SubmitResult
import com.daelim.kkutu.core.dto.TimeoutResult
import com.daelim.kkutu.service.GamePlayService
import com.daelim.kkutu.service.GameSessionService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * [Large] 게임 진행 API E2E — 단어 제출(수락/거부), 타임아웃. KAN-57 게임 이벤트.
 * @WebMvcTest로 컨트롤러만 로드, 서비스는 @MockBean.
 */
@WebMvcTest(GameController::class)
class GameControllerSpec @Autowired constructor(
	private val mockMvc: MockMvc,
) {
	@MockBean
	private lateinit var gamePlayService: GamePlayService

	@MockBean
	private lateinit var gameSessionService: GameSessionService

	private val roomCode = "A3F9"

	// ── 케이스 1: 올바른 단어 → 200 + accepted ──
	@Test
	@DisplayName("올바른 단어 제출 시 200 OK와 수락 결과를 반환한다")
	fun `올바른 단어 제출 200`() {
		given(gamePlayService.submitWord(roomCode, "jinx", "린스"))
			.willReturn(SubmitResult(accepted = true, reason = ValidationResult.ACCEPTED, nextPlayer = "user2"))

		mockMvc.perform(
			post("/game/word").param("roomCode", roomCode).param("player", "jinx").param("word", "린스")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.accepted").value(true))
			.andExpect(jsonPath("$.nextPlayer").value("user2"))
	}

	// ── 케이스 2: 잘못된 단어 → 400 + 거부 사유 ──
	@Test
	@DisplayName("거부된 단어 제출 시 400 Bad Request와 거부 사유를 반환한다")
	fun `거부된 단어 제출 400`() {
		given(gamePlayService.submitWord(roomCode, "jinx", "사과"))
			.willReturn(SubmitResult(accepted = false, reason = ValidationResult.WRONG_START, nextPlayer = null))

		mockMvc.perform(
			post("/game/word").param("roomCode", roomCode).param("player", "jinx").param("word", "사과")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.accepted").value(false))
			.andExpect(jsonPath("$.reason").value("WRONG_START"))
	}

	// ── 케이스 3: 타임아웃 → 200 + 탈락/다음턴 ──
	@Test
	@DisplayName("타임아웃 요청 시 200 OK와 탈락·다음 턴 정보를 반환한다")
	fun `타임아웃 200`() {
		given(gameSessionService.timeoutTurn(roomCode, "jinx"))
			.willReturn(TimeoutResult(eliminatedPlayer = "jinx", nextPlayer = "user2", eliminated = true))

		mockMvc.perform(
			post("/game/timeout").param("roomCode", roomCode).param("player", "jinx")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.eliminatedPlayer").value("jinx"))
			.andExpect(jsonPath("$.nextPlayer").value("user2"))
			.andExpect(jsonPath("$.eliminated").value(true))
	}
}
