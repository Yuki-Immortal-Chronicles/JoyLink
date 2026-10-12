package com.joylink;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.joylink.catalog.mapper.GameCatalogMapper;
import com.joylink.auth.mapper.UserAccountMapper;
import com.joylink.address.mapper.UserAddressMapper;
import com.joylink.cart.mapper.RentalCartMapper;
import com.joylink.order.mapper.RentalOrderMapper;
import com.joylink.payment.mapper.PaymentMapper;

@SpringBootTest
@ActiveProfiles("test")
class JoyLinkBackendApplicationTests {

    @MockitoBean
    private com.joylink.mail.mapper.ShipmentEmailMapper shipmentEmailMapper;

    @MockitoBean
    private com.joylink.shipment.mapper.ShipmentMapper shipmentMapper;

	@MockitoBean
	private GameCatalogMapper gameCatalogMapper;

	@MockitoBean
	private UserAccountMapper userAccountMapper;

	@MockitoBean
	private RentalCartMapper rentalCartMapper;

	@MockitoBean
	private UserAddressMapper userAddressMapper;

	@MockitoBean
	private RentalOrderMapper rentalOrderMapper;

	@MockitoBean
	private PaymentMapper paymentMapper;

	@Test
	void contextLoads() {
	}

}
