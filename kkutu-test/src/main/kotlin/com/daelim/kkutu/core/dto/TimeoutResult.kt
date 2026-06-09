package com.daelim.kkutu.core.dto

/**
 * 턴 타임아웃 처리 결과.
 * @param eliminatedPlayer 탈락(또는 요청) 대상 플레이어
 * @param nextPlayer       다음 차례 플레이어
 * @param eliminated       실제 탈락 처리 여부 (현재 차례가 아닌 요청이면 false)
 */
data class TimeoutResult(
	val eliminatedPlayer: String,
	val nextPlayer: String,
	val eliminated: Boolean,
)
