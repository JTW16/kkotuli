package com.daelim.kkutu.controller

import com.daelim.kkutu.core.dto.Room
import com.daelim.kkutu.service.GameRoomService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 방 REST API — 생성/참가/목록 (방 CRUD는 REST, 게임 중은 WebSocket).
 * 관련 이슈: KAN-45(방코드 생성), KAN-71(무효코드 차단), KAN-62(참가)
 */
@RestController
@RequestMapping("/rooms")
class GameRoomController(
	private val gameRoomService: GameRoomService,
) {

	@PostMapping
	fun create(@RequestParam host: String, @RequestParam maxPlayers: Int): Room =
		gameRoomService.createRoom(host, maxPlayers)

	@PostMapping("/{code}/join")
	fun join(@PathVariable code: String, @RequestParam nickname: String): Map<String, Any> {
		gameRoomService.join(code, nickname)
		return mapOf("joined" to true)
	}

	@GetMapping
	fun list(): List<String> = gameRoomService.getRoomList()

	/** 무효한 방 코드 등 잘못된 요청 → 400 Bad Request (KAN-71). */
	@ExceptionHandler(IllegalArgumentException::class)
	fun handleInvalid(e: IllegalArgumentException): ResponseEntity<Map<String, String?>> =
		ResponseEntity.badRequest().body(mapOf("error" to e.message))
}
