package com.daelim.kkutu.core.dto

/** 방 상태 (Redis room:{code} HASH의 status 필드). */
enum class RoomStatus { WAITING, PLAYING, FINISHED }

/**
 * 게임 방.
 * @param code       4자리 영숫자 방 코드 (예: A3F9)
 * @param host       방장 닉네임
 * @param maxPlayers 최대 인원 (gap #6 기본값 확정 시 반영)
 */
data class Room(
	val code: String,
	val host: String,
	val maxPlayers: Int,
	val status: RoomStatus = RoomStatus.WAITING,
)
