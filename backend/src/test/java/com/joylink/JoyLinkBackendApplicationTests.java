package com.joylink;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.joylink.catalog.mapper.GameCatalogMapper;
import com.joylink.auth.mapper.UserAccountMapper;

@SpringBootTest
@ActiveProfiles("test")
class JoyLinkBackendApplicationTests {

	@MockitoBean
	private GameCatalogMapper gameCatalogMapper;

	@MockitoBean
	private UserAccountMapper userAccountMapper;

	@Test
	void contextLoads() {
	}

}
