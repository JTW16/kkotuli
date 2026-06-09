package com.daelim.kkutu.client

/**
 * 국립국어원 표준국어대사전 단어 실존 확인.
 * 구현체 책임: Redis 24h 캐시 → 미스 시 외부 API 호출 → 장애 시 Fallback(통과).
 * (KAN-40에서 구현·검증. 본 인터페이스는 검증 로직과 외부 의존성 분리를 위한 추상화.)
 */
interface DictionaryClient {
	fun exists(word: String): Boolean
}
