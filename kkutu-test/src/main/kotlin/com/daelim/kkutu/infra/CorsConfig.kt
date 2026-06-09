package com.daelim.kkutu.infra

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * CORS 설정 — 프론트(React) 개발 서버에서의 REST 호출 허용.
 * 운영 배포 시 allowedOriginPatterns를 실제 도메인으로 좁힐 것.
 */
@Configuration
class CorsConfig : WebMvcConfigurer {
	override fun addCorsMappings(registry: CorsRegistry) {
		registry.addMapping("/**")
			.allowedOriginPatterns("*")
			.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
	}
}
