package com.daelim.kkutu.repository

/**
 * 점수 저장소. Redis ZSET kkutu:room:{code}:scores (랭킹).
 * 점수 가산 규칙(gap#5)은 별개 — 본 저장소는 저장/조회/초기화만 담당.
 */
interface ScoreRepository {
	fun getScores(roomCode: String): Map<String, Int>
	/** 게임 종료/나가기 시 점수 초기화 (KAN-33). */
	fun clear(roomCode: String)
}
