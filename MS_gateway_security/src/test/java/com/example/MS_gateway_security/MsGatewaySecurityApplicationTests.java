package com.example.MS_gateway_security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"jwt.secret=test-only-gmoon-jwt-secret-not-for-production-use",
		"spring.datasource.url=jdbc:h2:mem:msseguridad;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false",
		"eureka.client.enabled=false",
		"spring.cloud.discovery.enabled=false"
})
class MsGatewaySecurityApplicationTests {

	@Test
	void contextLoads() {
	}

}
