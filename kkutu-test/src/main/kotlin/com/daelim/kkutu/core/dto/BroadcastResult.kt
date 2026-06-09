package com.daelim.kkutu.core.dto

/**
 * 채팅 브로드캐스트 결과.
 * @param recipients 메시지를 전달받는 방 참가자 목록
 * @param message    전달된 메시지
 */
data class BroadcastResult(
	val recipients: List<String>,
	val message: String,
)
