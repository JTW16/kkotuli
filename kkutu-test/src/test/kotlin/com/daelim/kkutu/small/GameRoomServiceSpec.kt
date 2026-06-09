package com.daelim.kkutu.small

import com.daelim.kkutu.core.dto.Room
import com.daelim.kkutu.repository.RoomRepository
import com.daelim.kkutu.service.GameRoomService
import com.daelim.kkutu.support.RoomCodeGenerator
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.never
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension

/**
 * [Small] 방 생성 / 참가 — KAN-45 방 코드 생성, KAN-71 무효 코드 진입 차단
 * 순수 Mockito 단위 테스트. RoomRepository·RoomCodeGenerator는 @Mock.
 */
@ExtendWith(MockitoExtension::class)
class GameRoomServiceSpec {

	@Mock
	private lateinit var roomRepository: RoomRepository

	@Mock
	private lateinit var roomCodeGenerator: RoomCodeGenerator

	@InjectMocks
	private lateinit var gameRoomService: GameRoomService

	// ── 케이스 1: 방 생성 — 코드 발급 + 저장 ──
	@Test
	@DisplayName("방 생성 시 4자리 코드를 발급하고 저장한다")
	fun `방을 생성한다`() {
		// Given
		given(roomCodeGenerator.generate()).willReturn("A3F9")
		given(roomRepository.existsByCode("A3F9")).willReturn(false)

		// When
		val room = gameRoomService.createRoom("jinx", 4)

		// Then
		assertEquals("A3F9", room.code)
		assertEquals("jinx", room.host)
		assertEquals(4, room.maxPlayers)
		verify(roomRepository).save(room)
	}

	// ── 케이스 2: 코드 충돌 시 재발급 ──
	@Test
	@DisplayName("생성한 코드가 이미 존재하면 새 코드를 재발급한다")
	fun `코드 충돌 시 재발급한다`() {
		// Given - 첫 코드는 중복, 두 번째 코드는 사용 가능
		given(roomCodeGenerator.generate()).willReturn("A3F9", "B2K1")
		given(roomRepository.existsByCode("A3F9")).willReturn(true)
		given(roomRepository.existsByCode("B2K1")).willReturn(false)

		// When
		val room = gameRoomService.createRoom("jinx", 4)

		// Then
		assertEquals("B2K1", room.code)
	}

	// ── 케이스 3: 정상 참가 ──
	@Test
	@DisplayName("존재하는 방 코드로 참가하면 참가자가 추가된다")
	fun `존재하는 방에 참가한다`() {
		// Given
		given(roomRepository.existsByCode("A3F9")).willReturn(true)

		// When
		gameRoomService.join("A3F9", "user2")

		// Then
		verify(roomRepository).addPlayer("A3F9", "user2")
	}

	// ── 케이스 4: 무효 코드 진입 차단 (KAN-71) ──
	@Test
	@DisplayName("존재하지 않는 방 코드로 참가 시 예외가 발생한다")
	fun `무효한 방 코드는 참가를 차단한다`() {
		// Given
		given(roomRepository.existsByCode("XXXX")).willReturn(false)

		// When & Then
		val exception = assertThrows(IllegalArgumentException::class.java) {
			gameRoomService.join("XXXX", "user2")
		}
		assertEquals("존재하지 않는 방입니다", exception.message)
	}

	// ── 케이스 5: 방 목록 조회 ──
	@Test
	@DisplayName("활성 방 코드 목록을 반환한다")
	fun `방 목록을 조회한다`() {
		// Given
		given(roomRepository.findAllCodes()).willReturn(listOf("A3F9", "B2K1"))

		// When
		val list = gameRoomService.getRoomList()

		// Then
		assertEquals(listOf("A3F9", "B2K1"), list)
	}

	// ── 케이스 6: 방장 퇴장 → 방 종료 (KAN-67) ──
	@Test
	@DisplayName("방장이 퇴장하면 방이 종료된다")
	fun `방장 퇴장 시 방이 종료된다`() {
		// Given - 방장은 jinx
		given(roomRepository.existsByCode("A3F9")).willReturn(true)
		given(roomRepository.getHost("A3F9")).willReturn("jinx")

		// When
		val result = gameRoomService.leave("A3F9", "jinx")

		// Then
		assertTrue(result.roomClosed)
		verify(roomRepository).delete("A3F9")
		verify(roomRepository, never()).removePlayer("A3F9", "jinx")
	}

	// ── 케이스 7: 일반 참가자 퇴장 → 방 유지, 참가자만 제거 ──
	@Test
	@DisplayName("일반 참가자가 퇴장하면 방은 유지되고 해당 참가자만 제거된다")
	fun `일반 참가자 퇴장 시 방은 유지된다`() {
		// Given - 방장은 jinx, 퇴장자는 user2
		given(roomRepository.existsByCode("A3F9")).willReturn(true)
		given(roomRepository.getHost("A3F9")).willReturn("jinx")
		given(roomRepository.getPlayers("A3F9")).willReturn(listOf("jinx", "player3"))

		// When
		val result = gameRoomService.leave("A3F9", "user2")

		// Then
		assertFalse(result.roomClosed)
		assertEquals(listOf("jinx", "player3"), result.remainingPlayers)
		verify(roomRepository).removePlayer("A3F9", "user2")
		verify(roomRepository, never()).delete("A3F9")
	}
}
