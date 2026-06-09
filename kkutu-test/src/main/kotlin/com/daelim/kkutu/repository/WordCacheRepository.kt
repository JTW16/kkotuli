package com.daelim.kkutu.repository

/**
 * 단어 검증 결과 캐시. Redis STRING kkutu:word:cache:{word} (TTL 24h).
 * @return get: 캐시된 결과(true/false), 미스면 null
 */
interface WordCacheRepository {
	fun get(word: String): Boolean?
	fun put(word: String, exists: Boolean)
}
