package com.daelim.kkutu.client

import com.daelim.kkutu.repository.WordCacheRepository
import org.springframework.stereotype.Component

/**
 * 단어 실존 확인 — Redis 캐시 우선, 미스 시 사전 API 호출 후 캐시.
 * API 장애 시 Fallback(통과 처리)으로 서비스 가용성 확보. (KAN-40, 설계 문서)
 */
@Component
class CachedDictionaryClient(
	private val wordCacheRepository: WordCacheRepository,
	private val standardDictionaryApi: StandardDictionaryApi,
) : DictionaryClient {

	override fun exists(word: String): Boolean {
		// 캐시 적중 시 즉시 반환 (외부 API 호출 회피)
		wordCacheRepository.get(word)?.let { return it }
		return try {
			val exists = standardDictionaryApi.lookup(word)
			wordCacheRepository.put(word, exists) // 24h 캐시
			exists
		} catch (e: Exception) {
			// API 장애 시 Fallback: 통과 처리 (단일 검증 실패로 게임 중단 방지)
			true
		}
	}
}
