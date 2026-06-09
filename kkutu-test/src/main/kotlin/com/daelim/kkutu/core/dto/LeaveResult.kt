package com.daelim.kkutu.core.dto

/**
 * 방 퇴장 처리 결과.
 * @param roomClosed       방장 퇴장으로 방이 종료되었는지 (KAN-67)
 * @param remainingPlayers 종료되지 않은 경우 남은 참가자
 */
data class LeaveResult(
	val roomClosed: Boolean,
	val remainingPlayers: List<String>,
)
