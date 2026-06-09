package com.daelim.kkutu.large

import com.daelim.kkutu.controller.GameRoomController
import com.daelim.kkutu.core.dto.Room
import com.daelim.kkutu.service.GameRoomService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willThrow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * [Large] 방 REST API E2E — 생성/참가/목록, 무효 코드 차단(KAN-71).
 * @WebMvcTest로 컨트롤러 + MVC 계층만 로드, GameRoomService는 @MockBean.
 */
@WebMvcTest(GameRoomController::class)
class GameRoomControllerSpec @Autowired constructor(
	private val mockMvc: MockMvc,
) {
	@MockBean
	private lateinit var gameRoomService: GameRoomService

	// ── 케이스 1: 방 생성 API ──
	@Test
	@DisplayName("방 생성 요청 시 200 OK와 방 정보를 반환한다")
	fun `방 생성 API`() {
		given(gameRoomService.createRoom("jinx", 4)).willReturn(Room("A3F9", "jinx", 4))

		mockMvc.perform(
			post("/rooms").param("host", "jinx").param("maxPlayers", "4")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value("A3F9"))
			.andExpect(jsonPath("$.host").value("jinx"))
			.andExpect(jsonPath("$.maxPlayers").value(4))
	}

	// ── 케이스 2: 정상 참가 API ──
	@Test
	@DisplayName("존재하는 방 참가 요청 시 200 OK를 반환한다")
	fun `방 참가 API`() {
		mockMvc.perform(
			post("/rooms/A3F9/join").param("nickname", "user2")
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.joined").value(true))
	}

	// ── 케이스 3: 무효 코드 참가 → 400 (KAN-71) ──
	@Test
	@DisplayName("존재하지 않는 방 참가 요청 시 400 Bad Request를 반환한다")
	fun `무효 코드 참가 시 400`() {
		willThrow(IllegalArgumentException("존재하지 않는 방입니다"))
			.given(gameRoomService).join("XXXX", "user2")

		mockMvc.perform(
			post("/rooms/XXXX/join").param("nickname", "user2")
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.error").value("존재하지 않는 방입니다"))
	}

	// ── 케이스 4: 방 목록 API ──
	@Test
	@DisplayName("방 목록 요청 시 200 OK와 코드 목록을 반환한다")
	fun `방 목록 API`() {
		given(gameRoomService.getRoomList()).willReturn(listOf("A3F9", "B2K1"))

		mockMvc.perform(get("/rooms"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$[0]").value("A3F9"))
			.andExpect(jsonPath("$[1]").value("B2K1"))
	}
}
