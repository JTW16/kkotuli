package com.daelim.kkutu.service

import com.daelim.kkutu.core.dto.LeaveResult
import com.daelim.kkutu.core.dto.Room
import com.daelim.kkutu.repository.RoomRepository
import com.daelim.kkutu.support.RoomCodeGenerator
import org.springframework.stereotype.Service

/**
 * 방 생성 / 참가 / 조회.
 *
 * Redis 키: kkutu:rooms:index(ZSET), kkutu:room:{code}(HASH), :players(LIST)
 * 관련 이슈: KAN-45(방코드 생성), KAN-71(무효코드 차단), KAN-68(무작위코드 발급),
 *           KAN-69(코드로 입장), KAN-13(방만들기), KAN-62(참가하기)
 */
@Service
class GameRoomService(
	private val roomRepository: RoomRepository,
	private val roomCodeGenerator: RoomCodeGenerator,
) {
	/** 고유한 4자리 코드를 발급하여 방을 생성한다 (충돌 시 재발급). */
	fun createRoom(host: String, maxPlayers: Int): Room {
		var code = roomCodeGenerator.generate()
		while (roomRepository.existsByCode(code)) {
			code = roomCodeGenerator.generate() // 코드 충돌 시 재발급
		}
		val room = Room(code = code, host = host, maxPlayers = maxPlayers)
		roomRepository.save(room)
		return room
	}

	/** 방 코드로 참가한다. 존재하지 않는 코드면 거부한다(KAN-71). */
	fun join(roomCode: String, nickname: String) {
		require(roomRepository.existsByCode(roomCode)) { "존재하지 않는 방입니다" }
		roomRepository.addPlayer(roomCode, nickname)
	}

	/** 활성 방 코드 목록. */
	fun getRoomList(): List<String> = roomRepository.findAllCodes()

	/**
	 * 방 퇴장. 방장이 나가면 방을 종료(남은 인원도 퇴장, KAN-67),
	 * 일반 참가자가 나가면 해당 참가자만 제거한다.
	 */
	fun leave(roomCode: String, nickname: String): LeaveResult {
		require(roomRepository.existsByCode(roomCode)) { "존재하지 않는 방입니다" }
		if (nickname == roomRepository.getHost(roomCode)) {
			// 방장 퇴장 → 방 종료 (남은 인원도 함께 퇴장)
			roomRepository.delete(roomCode)
			return LeaveResult(roomClosed = true, remainingPlayers = emptyList())
		}
		roomRepository.removePlayer(roomCode, nickname)
		return LeaveResult(roomClosed = false, remainingPlayers = roomRepository.getPlayers(roomCode))
	}
}
