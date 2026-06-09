package com.daelim.kkutu.service

import com.daelim.kkutu.core.dto.RankEntry
import com.daelim.kkutu.core.dto.TimeoutResult
import com.daelim.kkutu.repository.ScoreRepository
import com.daelim.kkutu.repository.TurnRepository
import org.springframework.stereotype.Service

/**
 * 게임 세션 — 턴 순환 / 타이머 / 탈락 / (점수·결과는 KAN-33).
 *
 * Redis 키: kkutu:room:{code}:turn(HASH, deadline=+10s), :players(LIST), :alive(SET),
 *           보조 kkutu:turns:deadlines(ZSET)
 * 타이머: @Scheduled 매초 → deadline 만료 방 탈락 처리 후 다음 턴 전환
 * 관련 이슈: KAN-16(끝말잇기 로직), KAN-32(턴/타이머), KAN-33(결과 정산)
 */
@Service
class GameSessionService(
	private val turnRepository: TurnRepository,
	private val scoreRepository: ScoreRepository,
) {
	/** 다음 생존 플레이어로 턴 이동 (탈락자는 건너뜀, 순환). */
	fun nextTurn(roomCode: String): String {
		val current = turnRepository.getCurrentTurn(roomCode)
		val next = nextAlivePlayer(roomCode, current)
		turnRepository.setCurrentTurn(roomCode, next)
		return next
	}

	/** 현재 차례 플레이어 타임아웃 → 탈락 처리 후 다음 턴 전환. */
	fun timeoutTurn(roomCode: String, username: String): TimeoutResult {
		val current = turnRepository.getCurrentTurn(roomCode)
		// 현재 차례가 아닌 사용자의 타임아웃 요청은 무시 (중복/지연 요청 방어)
		if (username != current) {
			return TimeoutResult(eliminatedPlayer = username, nextPlayer = current, eliminated = false)
		}
		turnRepository.eliminate(roomCode, username)
		val next = nextAlivePlayer(roomCode, username)
		turnRepository.setCurrentTurn(roomCode, next)
		return TimeoutResult(eliminatedPlayer = username, nextPlayer = next, eliminated = true)
	}

	/** 최종 순위 — 점수 내림차순으로 집계 (KAN-33 결과 정산). */
	fun getRanking(roomCode: String): List<RankEntry> =
		scoreRepository.getScores(roomCode)
			.entries
			.sortedByDescending { it.value }
			.mapIndexed { index, e -> RankEntry(rank = index + 1, player = e.key, score = e.value) }

	/** 나가기 시 결과/점수 초기화 (KAN-33). */
	fun resetResult(roomCode: String) {
		scoreRepository.clear(roomCode)
	}

	/** players 순서에서 from 다음의 생존 플레이어를 순환 탐색. */
	private fun nextAlivePlayer(roomCode: String, from: String): String {
		val players = turnRepository.getPlayers(roomCode)
		val alive = turnRepository.getAlivePlayers(roomCode)
		val start = players.indexOf(from)
		for (offset in 1..players.size) {
			val candidate = players[(start + offset) % players.size]
			if (candidate in alive) return candidate
		}
		return from // 다른 생존자가 없으면 자신 (게임 종료 직전)
	}
}
