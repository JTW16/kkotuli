package com.daelim.kkutu.repository

import com.daelim.kkutu.core.dto.Room

/**
 * 방 저장소. Redis: kkutu:rooms:index(ZSET), kkutu:room:{code}(HASH),
 *                  kkutu:room:{code}:players(LIST)
 * 구현체는 추후 TDD로 추가.
 */
interface RoomRepository {
	fun existsByCode(code: String): Boolean
	fun save(room: Room): Room
	fun findAllCodes(): List<String>
	fun addPlayer(code: String, nickname: String)
	fun getPlayers(code: String): List<String>
	fun getHost(code: String): String
	fun removePlayer(code: String, nickname: String)
	/** 방과 관련된 모든 키 삭제 (room:{code}:* + rooms:index). */
	fun delete(code: String)
}
