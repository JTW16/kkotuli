package com.daelim.kkutu.core.dto

import com.daelim.kkutu.core.ValidationResult

/**
 * 단어 제출 처리 결과.
 * @param accepted   단어가 수락되었는지
 * @param reason     판정 사유 (수락/거부 모두)
 * @param nextPlayer 수락 시 다음 차례 플레이어 (거부 시 null)
 */
data class SubmitResult(
	val accepted: Boolean,
	val reason: ValidationResult,
	val nextPlayer: String?,
)
