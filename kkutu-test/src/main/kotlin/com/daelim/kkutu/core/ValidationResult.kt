package com.daelim.kkutu.core

/**
 * 단어 검증 결과 (일관된 계약 — 예외/불리언 혼용 대신 enum 단일 반환).
 */
enum class ValidationResult {
	ACCEPTED,           // 유효한 단어
	WRONG_START,        // 직전 단어 끝글자로 시작하지 않음
	DUPLICATED,         // 이미 사용된 단어
	NOT_IN_DICTIONARY,  // 사전에 존재하지 않음
	NOT_YOUR_TURN,      // 현재 차례가 아닌 플레이어의 제출
}
