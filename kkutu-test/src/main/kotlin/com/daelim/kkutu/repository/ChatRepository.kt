package com.daelim.kkutu.repository

/**
 * 채팅 기록 저장소. Redis LIST kkutu:room:{code}:chat (최근 100개 + TTL).
 * 구현체는 추후 TDD로 추가 (LPUSH + LTRIM 0 99 + EXPIRE).
 */
interface ChatRepository {
	fun saveMessage(roomCode: String, sender: String, message: String)
}
