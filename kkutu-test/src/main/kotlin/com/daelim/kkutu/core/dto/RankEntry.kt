package com.daelim.kkutu.core.dto

/**
 * 최종 순위 한 줄.
 * @param rank   순위 (1부터, 점수 내림차순)
 * @param player 플레이어 닉네임
 * @param score  점수
 */
data class RankEntry(
	val rank: Int,
	val player: String,
	val score: Int,
)
