package com.daelim.kkutu.controller

import com.daelim.kkutu.core.dto.SubmitResult
import com.daelim.kkutu.core.dto.TimeoutResult
import com.daelim.kkutu.service.GamePlayService
import com.daelim.kkutu.service.GameSessionService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 게임 진행 REST API — 단어 제출 / 타임아웃.
 * (실시간 이벤트 전파는 WebSocket/STOMP 핸들러가 별도 담당.)
 * 관련 이슈: KAN-16(끝말잇기 로직), KAN-32(턴/타이머), KAN-57(게임 이벤트)
 */
@RestController
@RequestMapping("/game")
class GameController(
	private val gamePlayService: GamePlayService,
	private val gameSessionService: GameSessionService,
) {

	/** 단어 제출 — 수락 시 200, 거부 시 400. */
	@PostMapping("/word")
	fun submit(
		@RequestParam roomCode: String,
		@RequestParam player: String,
		@RequestParam word: String,
	): ResponseEntity<SubmitResult> {
		val result = gamePlayService.submitWord(roomCode, player, word)
		return if (result.accepted) ResponseEntity.ok(result)
		else ResponseEntity.badRequest().body(result)
	}

	/** 턴 타임아웃 — 탈락 처리 후 다음 턴 정보 반환. */
	@PostMapping("/timeout")
	fun timeout(
		@RequestParam roomCode: String,
		@RequestParam player: String,
	): TimeoutResult = gameSessionService.timeoutTurn(roomCode, player)
}
