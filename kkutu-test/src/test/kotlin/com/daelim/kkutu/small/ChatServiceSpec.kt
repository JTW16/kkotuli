package com.daelim.kkutu.small

import com.daelim.kkutu.repository.ChatRepository
import com.daelim.kkutu.repository.RoomRepository
import com.daelim.kkutu.service.ChatService
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension

/**
 * [Small] 채팅 브로드캐스트 — KAN-15 게임방 채팅, KAN-28 실시간 채팅
 * 순수 Mockito 단위 테스트. RoomRepository·ChatRepository는 @Mock.
 */
@ExtendWith(MockitoExtension::class)
class ChatServiceSpec {

	@Mock
	private lateinit var roomRepository: RoomRepository

	@Mock
	private lateinit var chatRepository: ChatRepository

	@InjectMocks
	private lateinit var chatService: ChatService

	private val roomCode = "A3F9"

	// ── 케이스 1: 메시지가 방의 모든 참가자에게 전달되고 기록된다 ──
	@Test
	@DisplayName("한 유저의 메시지가 방의 모든 참가자에게 전달되고 기록된다")
	fun `메시지를 방 전체에 브로드캐스트한다`() {
		// Given
		given(roomRepository.existsByCode(roomCode)).willReturn(true)
		given(roomRepository.getPlayers(roomCode)).willReturn(listOf("jinx", "user2", "player3"))

		// When
		val result = chatService.broadcast(roomCode, "jinx", "안녕")

		// Then
		assertEquals(3, result.recipients.size)
		assertTrue(result.recipients.contains("user2"))
		assertTrue(result.recipients.contains("player3"))
		assertEquals("안녕", result.message)
		verify(chatRepository).saveMessage(roomCode, "jinx", "안녕")
	}

	// ── 케이스 2: 존재하지 않는 방에 전송 시 예외 ──
	@Test
	@DisplayName("존재하지 않는 방에 메시지 전송 시 예외가 발생한다")
	fun `존재하지 않는 방은 전송을 차단한다`() {
		// Given
		given(roomRepository.existsByCode("XXXX")).willReturn(false)

		// When & Then
		val exception = assertThrows(IllegalArgumentException::class.java) {
			chatService.broadcast("XXXX", "jinx", "안녕")
		}
		assertEquals("존재하지 않는 방입니다", exception.message)
	}
}
