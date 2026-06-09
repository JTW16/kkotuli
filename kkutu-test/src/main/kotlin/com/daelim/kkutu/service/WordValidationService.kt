package com.daelim.kkutu.service

import com.daelim.kkutu.client.DictionaryClient
import com.daelim.kkutu.core.ValidationResult
import com.daelim.kkutu.repository.UsedWordRepository
import org.springframework.stereotype.Service

/**
 * 단어 검증 — 4단계 (빠른 검증 먼저, 느린 API 마지막):
 *   ① 현재 턴 세션(GameSessionService 책임)  ② 끝글자 일치  ③ 중복(SET)  ④ 실존(사전 API)
 *
 * Redis 키: kkutu:room:{code}:usedWords(SET), kkutu:word:cache:{word}(STRING, 24h)
 * 관련 이슈: KAN-31(코어 규칙·유효성), KAN-72(중복 실패), KAN-36/40(사전 API)
 */
@Service
class WordValidationService(
	private val usedWordRepository: UsedWordRepository,
	private val dictionaryClient: DictionaryClient,
) {
	/**
	 * 단어 유효성 검증.
	 * @param lastWord 직전 단어 (첫 턴이면 null → 끝글자 검사 생략)
	 */
	fun validate(roomCode: String, lastWord: String?, word: String): ValidationResult {
		// ② 끝글자 일치 (메모리 연산, 첫 턴은 생략) — 가장 빠른 검증부터
		if (lastWord != null && word.firstOrNull() != lastWord.lastOrNull()) {
			return ValidationResult.WRONG_START
		}
		// ③ 중복 단어 (Redis SET) — 느린 API 호출 이전에 차단
		if (usedWordRepository.isUsed(roomCode, word)) {
			return ValidationResult.DUPLICATED
		}
		// ④ 실존 단어 (사전 캐시/API) — 가장 느린 검증을 마지막에
		if (!dictionaryClient.exists(word)) {
			return ValidationResult.NOT_IN_DICTIONARY
		}
		return ValidationResult.ACCEPTED
	}
}
