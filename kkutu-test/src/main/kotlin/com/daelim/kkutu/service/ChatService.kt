package com.daelim.kkutu.service

import com.daelim.kkutu.core.dto.BroadcastResult
import com.daelim.kkutu.repository.ChatRepository
import com.daelim.kkutu.repository.RoomRepository
import org.springframework.stereotype.Service

/**
 * 게임방 채팅 — 브로드캐스트 / 기록 관리.
 *
 * Redis 키: kkutu:room:{code}:chat(LIST, 최근 100개 + TTL)
 * 전송: STOMP /topic (게임 이벤트와 토픽 분리)
 * 관련 이슈: KAN-15(게임방 채팅), KAN-28(멀티 브라우저 채팅 테스트)
 */
@Service
class ChatService(
	private val roomRepository: RoomRepository,
	private val chatRepository: ChatRepository,
) {
	/** 방의 모든 참가자에게 메시지를 전달하고 기록한다. 존재하지 않는 방이면 거부한다. */
	fun broadcast(roomCode: String, sender: String, message: String): BroadcastResult {
		require(roomRepository.existsByCode(roomCode)) { "존재하지 않는 방입니다" }
		chatRepository.saveMessage(roomCode, sender, message)
		val recipients = roomRepository.getPlayers(roomCode)
		return BroadcastResult(recipients = recipients, message = message)
	}
}
