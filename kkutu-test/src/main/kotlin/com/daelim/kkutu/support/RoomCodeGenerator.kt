package com.daelim.kkutu.support

/**
 * 방 코드 생성기. 구현체는 4자리 영숫자(예: A3F9)를 무작위 생성 (KAN-68).
 * 인터페이스로 분리하여 코드 충돌 재발급 로직을 결정적으로 테스트 가능하게 함.
 */
interface RoomCodeGenerator {
	fun generate(): String
}
