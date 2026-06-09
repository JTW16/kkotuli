package com.daelim.kkutu.repository

/**
 * 방별 사용된 단어 집합. Redis SET `kkutu:room:{code}:usedWords` (중복 검사 SISMEMBER).
 * 구현체는 추후 TDD로 추가 (현재는 검증 로직 단위 테스트용 추상화).
 */
interface UsedWordRepository {
	fun isUsed(roomCode: String, word: String): Boolean
	fun add(roomCode: String, word: String)
}
