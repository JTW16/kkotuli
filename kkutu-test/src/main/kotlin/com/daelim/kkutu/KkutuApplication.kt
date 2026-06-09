package com.daelim.kkutu

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

/**
 * 끝말잇기 "끄투리" 백엔드 진입점.
 * - 저장소: Redis 단독 (비회원·휘발성)
 * - 실시간: WebSocket + STOMP
 * - 동시성: Virtual Thread (application.yaml의 spring.threads.virtual.enabled=true)
 * - @EnableScheduling: 턴 타이머(@Scheduled 매초)용
 */
@SpringBootApplication
@EnableScheduling
class KkutuApplication

fun main(args: Array<String>) {
	runApplication<KkutuApplication>(*args)
}
