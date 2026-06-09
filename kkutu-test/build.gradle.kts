import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
	id("org.springframework.boot") version "3.2.5"
	id("io.spring.dependency-management") version "1.1.4"
	kotlin("jvm") version "1.9.23"
	kotlin("plugin.spring") version "1.9.23"
	// 주의: kotlin("plugin.jpa")는 제외 — 설계상 Redis 단독, JPA 미사용
}

group = "com.daelim"
version = "0.0.1-SNAPSHOT"

java {
	// 7주차 Virtual Thread 사용 위해 Java 21 (교수님 템플릿 17 → 21 상향, 2026-06-05 확정)
	sourceCompatibility = JavaVersion.VERSION_21
}

repositories {
	mavenCentral()
}

dependencies {
	// --- 웹 / 실시간 통신 ---
	implementation("org.springframework.boot:spring-boot-starter-web")          // REST (방 CRUD)
	implementation("org.springframework.boot:spring-boot-starter-websocket")    // WebSocket + STOMP (게임/채팅)

	// --- 저장소: Redis 단독 (JPA/JDBC/MySQL/H2 제외) ---
	implementation("org.springframework.boot:spring-boot-starter-data-redis")

	// --- Kotlin / JSON ---
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")

	// --- API 문서 ---
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0")

	// --- 테스트 (JUnit5 + Mockito + datafaker) ---
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("net.datafaker:datafaker:2.2.2")
}

tasks.withType<KotlinCompile> {
	kotlinOptions {
		freeCompilerArgs += "-Xjsr305=strict"
		jvmTarget = "21"
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
