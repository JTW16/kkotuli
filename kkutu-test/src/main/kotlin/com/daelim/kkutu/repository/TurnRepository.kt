package com.daelim.kkutu.repository

/**
 * 턴/생존 상태 저장소.
 * Redis: kkutu:room:{code}:players(LIST, 턴 순서), :turn(HASH, currentPlayer),
 *        :alive(SET, 생존자)
 * 구현체는 추후 TDD로 추가 (현재는 턴 로직 단위 테스트용 추상화).
 */
interface TurnRepository {
	/** 입장 순서 = 턴 순서 */
	fun getPlayers(roomCode: String): List<String>
	fun getCurrentTurn(roomCode: String): String
	fun setCurrentTurn(roomCode: String, player: String)
	/** 아직 탈락하지 않은 생존 플레이어 */
	fun getAlivePlayers(roomCode: String): Set<String>
	fun eliminate(roomCode: String, player: String)
	/** 직전 제출 단어 (끝글자 비교용, 첫 턴이면 null). */
	fun getLastWord(roomCode: String): String?
	fun setLastWord(roomCode: String, word: String)
}
