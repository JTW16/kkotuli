package com.daelim.kkutu.small

import com.daelim.kkutu.client.CachedDictionaryClient
import com.daelim.kkutu.client.StandardDictionaryApi
import com.daelim.kkutu.repository.WordCacheRepository
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension

/**
 * [Small] 단어 사전 캐시/Fallback — KAN-40 사전 API 호출 및 데이터 반환 검증
 * Redis 캐시 우선 → 미스 시 API 호출 후 캐시 → API 장애 시 Fallback(통과).
 * 순수 Mockito 단위 테스트.
 */
@ExtendWith(MockitoExtension::class)
class CachedDictionaryClientSpec {

	@Mock
	private lateinit var wordCacheRepository: WordCacheRepository

	@Mock
	private lateinit var standardDictionaryApi: StandardDictionaryApi

	@InjectMocks
	private lateinit var cachedDictionaryClient: CachedDictionaryClient

	// ── 케이스 1: 캐시 적중 → 캐시값 반환, API 미호출 ──
	@Test
	@DisplayName("캐시에 적중하면 캐시값을 반환하고 API를 호출하지 않는다")
	fun `캐시 적중 시 API를 호출하지 않는다`() {
		// Given
		given(wordCacheRepository.get("린스")).willReturn(true)

		// When
		val result = cachedDictionaryClient.exists("린스")

		// Then
		assertTrue(result)
		verify(standardDictionaryApi, never()).lookup("린스")
	}

	// ── 케이스 2: 캐시 미스 → API 호출 + 결과 캐시 ──
	@Test
	@DisplayName("캐시 미스 시 API를 호출하고 결과를 캐시에 저장한다")
	fun `캐시 미스 시 API 호출 후 캐시한다`() {
		// Given
		given(wordCacheRepository.get("린스")).willReturn(null)
		given(standardDictionaryApi.lookup("린스")).willReturn(true)

		// When
		val result = cachedDictionaryClient.exists("린스")

		// Then
		assertTrue(result)
		verify(standardDictionaryApi).lookup("린스")
		verify(wordCacheRepository).put("린스", true)
	}

	// ── 케이스 3: API 장애 → Fallback(통과 처리) ──
	@Test
	@DisplayName("API 장애 시 Fallback으로 통과 처리한다")
	fun `API 장애 시 Fallback으로 통과시킨다`() {
		// Given
		given(wordCacheRepository.get("린스")).willReturn(null)
		given(standardDictionaryApi.lookup("린스")).willThrow(RuntimeException("API down"))

		// When
		val result = cachedDictionaryClient.exists("린스")

		// Then
		assertTrue(result) // 장애 시 통과(서비스 가용성)
	}

	// ── 케이스 4: 캐시 적중(false) → false 반환 ──
	@Test
	@DisplayName("캐시에 '없음'으로 적중하면 false를 반환한다")
	fun `캐시에 없음으로 적중하면 false`() {
		// Given
		given(wordCacheRepository.get("ㅁㄴㅇ")).willReturn(false)

		// When
		val result = cachedDictionaryClient.exists("ㅁㄴㅇ")

		// Then
		assertFalse(result)
	}
}
