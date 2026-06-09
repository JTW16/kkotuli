package com.daelim.kkutu.service

import com.daelim.kkutu.core.ValidationResult
import com.daelim.kkutu.core.dto.SubmitResult
import com.daelim.kkutu.repository.TurnRepository
import com.daelim.kkutu.repository.UsedWordRepository
import org.springframework.stereotype.Service

/**
 * 단어 제출 오케스트레이션 — 검증(WordValidationService) → 통과 시 단어 기록·턴 이동(GameSessionService).
 * 게임 진행의 핵심 동작. 관련 이슈: KAN-16(끝말잇기 로직), KAN-31(규칙), KAN-57(통신 흐름)
 */
@Service
class GamePlayService(
	private val wordValidationService: WordValidationService,
	private val gameSessionService: GameSessionService,
	private val turnRepository: TurnRepository,
	private val usedWordRepository: UsedWordRepository,
) {
	fun submitWord(roomCode: String, player: String, word: String): SubmitResult {
		// 1) 턴 소유 확인 — 차례가 아니면 검증 없이 거부
		if (turnRepository.getCurrentTurn(roomCode) != player) {
			return SubmitResult(accepted = false, reason = ValidationResult.NOT_YOUR_TURN, nextPlayer = null)
		}
		// 2) 단어 검증 (끝글자 → 중복 → 실존)
		val lastWord = turnRepository.getLastWord(roomCode)
		val result = wordValidationService.validate(roomCode, lastWord, word)
		if (result != ValidationResult.ACCEPTED) {
			return SubmitResult(accepted = false, reason = result, nextPlayer = null)
		}
		// 3) 수락 — 사용 단어 기록 + 직전 단어 갱신 + 다음 턴
		usedWordRepository.add(roomCode, word)
		turnRepository.setLastWord(roomCode, word)
		val nextPlayer = gameSessionService.nextTurn(roomCode)
		return SubmitResult(accepted = true, reason = ValidationResult.ACCEPTED, nextPlayer = nextPlayer)
	}
}
