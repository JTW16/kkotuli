package com.daelim.kkutu.client

/**
 * 국립국어원 표준국어대사전 원시 API 호출 (실제 HTTP).
 * 구현체는 gap#4(엔드포인트/인증키) 확정 후 작성. 장애 시 예외를 던진다.
 * 캐시·Fallback 정책은 CachedDictionaryClient가 담당(이 인터페이스는 순수 호출만).
 */
interface StandardDictionaryApi {
	/** 단어가 사전에 존재하면 true. 호출 실패 시 예외. */
	fun lookup(word: String): Boolean
}
