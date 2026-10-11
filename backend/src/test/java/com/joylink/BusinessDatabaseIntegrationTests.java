package com.joylink;

import static org.assertj.core.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.*;
import javax.sql.DataSource;

import com.joylink.order.service.RentalOrderService;
import com.joylink.payment.service.PaymentService;
import com.joylink.payment.service.PaymentResult;
import com.joylink.payment.exception.PaymentOrderNotFoundException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 只接受显式提供的专用测试库；通过真实 Spring 事务代理和 MySQL 执行业务。 */
@SpringBootTest
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@EnabledIfEnvironmentVariable(named = "JOYLINK_TEST_DB_URL", matches = ".+/joylink_review_test")
class BusinessDatabaseIntegrationTests {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("JOYLINK_TEST_DB_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("JOYLINK_TEST_DB_USERNAME"));
        registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("JOYLINK_TEST_DB_PASSWORD", ""));
    }

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;
    @Autowired PaymentService payment;
    @Autowired RentalOrderService orders;
    @Autowired org.springframework.test.web.servlet.MockMvc mvc;

    @BeforeAll
    void schema() throws Exception {
        assertThat(jdbc.queryForObject("SELECT DATABASE()", String.class)).isEqualTo("joylink_review_test");
        String sql = Files.readString(Path.of("../database/schema.sql"), StandardCharsets.UTF_8)
                .replace("`joylink`", "`joylink_review_test`");
        try (var connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ByteArrayResource(sql.getBytes(StandardCharsets.UTF_8)));
        }
    }

    @BeforeEach
    void fixture() {
        jdbc.execute("DROP TRIGGER IF EXISTS reject_payment_test");
        for (String table : new String[]{"order_status_history", "payment_record", "rental_order_item",
                "order_shipping_address", "rental_order", "game_inventory", "game", "category", "user_account"}) {
            jdbc.update("DELETE FROM " + table);
        }
        jdbc.update("INSERT INTO user_account(id,email,password_hash,nickname) VALUES(7,'test@example.com','test-only','Test')");
        jdbc.update("INSERT INTO category(id,name) VALUES(1,'Test')");
        jdbc.update("INSERT INTO game(id,category_id,name,daily_rent,deposit,min_players,max_players,shelf_status) VALUES(1,1,'Test',2,10,1,1,'ON_SHELF'),(2,1,'Test 2',2,10,1,1,'ON_SHELF')");
        jdbc.update("INSERT INTO game_inventory(game_id,total_quantity,available_quantity) VALUES(1,1,1),(2,1,0)");
        order(101, 1);
    }

    void order(long id, long gameId) {
        jdbc.update("INSERT INTO rental_order(id,order_no,user_id,rental_days,rent_amount,deposit_amount,payable_amount) VALUES(?,?,7,3,6,10,16)", id, "TEST-" + id);
        jdbc.update("INSERT INTO rental_order_item(order_id,game_id,game_name_snapshot,daily_rent_snapshot,deposit_snapshot,rent_subtotal) VALUES(?,?,'Test',2,10,6)", id, gameId);
    }

    int number(String sql) { return jdbc.queryForObject(sql, Integer.class); }

    @Test
    void disabledAccountWithOldSessionCannotUseAnyBusinessEndpoint() throws Exception {
        jdbc.update("UPDATE user_account SET status='DISABLED' WHERE id=7");
        for (String path : new String[]{"/api/cart", "/api/addresses", "/api/orders", "/api/orders/101/payment/request"}) {
            var session = new org.springframework.mock.web.MockHttpSession();
            session.setAttribute(com.joylink.auth.controller.AuthController.SESSION_USER_ID, 7L);
            mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(path).session(session))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isUnauthorized());
            assertThat(session.isInvalid()).isTrue();
        }
    }

    @Test
    void failedPaymentSurvivesRefreshAndRetryAndNeverDoubleCharges() {
        jdbc.update("UPDATE game_inventory SET available_quantity=0 WHERE game_id=1");
        // 模拟旧版本曾使用随机请求号留下的失败记录。
        assertThat(payment.pay(7, 101, "old-browser-request").success()).isFalse();
        assertThat(number("SELECT COUNT(*) FROM payment_record WHERE status='FAILED'")).isEqualTo(1);
        String recovered = payment.requestNo(7, 101);
        assertThat(recovered).isEqualTo("old-browser-request");
        jdbc.update("UPDATE game_inventory SET available_quantity=1 WHERE game_id=1");
        assertThat(payment.pay(7, 101, recovered).success()).isTrue();
        assertThat(payment.pay(7, 101, payment.requestNo(7, 101)).success()).isTrue();
        assertThat(number("SELECT available_quantity FROM game_inventory WHERE game_id=1")).isZero();
        assertThat(number("SELECT COUNT(*) FROM order_status_history")).isEqualTo(1);
        assertThat(number("SELECT attempt_count FROM payment_record")).isEqualTo(2);
    }

    @Test
    void anotherUserCannotReadRequestNumberOrPay() {
        assertThatThrownBy(() -> payment.requestNo(8,101)).isInstanceOf(PaymentOrderNotFoundException.class);
        assertThatThrownBy(() -> payment.pay(8,101,"test")).isInstanceOf(PaymentOrderNotFoundException.class);
        assertThat(number("SELECT COUNT(*) FROM payment_record")).isZero();
    }

    @Test
    void oneUnavailableItemLeavesAllStockUntouched() {
        jdbc.update("INSERT INTO rental_order_item(order_id,game_id,game_name_snapshot,daily_rent_snapshot,deposit_snapshot,rent_subtotal) VALUES(101,2,'Test 2',2,10,6)");
        jdbc.update("UPDATE rental_order SET rent_amount=12,deposit_amount=20,payable_amount=32 WHERE id=101");
        assertThat(payment.pay(7,101,payment.requestNo(7,101)).success()).isFalse();
        assertThat(number("SELECT available_quantity FROM game_inventory WHERE game_id=1")).isEqualTo(1);
        assertThat(number("SELECT COUNT(*) FROM rental_order WHERE status='PENDING_PAYMENT'")).isEqualTo(1);
    }

    @Test
    void databaseErrorAfterStockUpdateRollsBackEveryWrite() {
        jdbc.execute("CREATE TRIGGER reject_payment_test BEFORE UPDATE ON rental_order FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='test rollback'");
        try {
            assertThatThrownBy(() -> payment.pay(7,101,payment.requestNo(7,101)))
                    .isInstanceOf(org.springframework.dao.DataAccessException.class);
            assertThat(number("SELECT available_quantity FROM game_inventory WHERE game_id=1")).isEqualTo(1);
            assertThat(number("SELECT COUNT(*) FROM payment_record")).isZero();
            assertThat(number("SELECT COUNT(*) FROM order_status_history")).isZero();
            assertThat(number("SELECT COUNT(*) FROM rental_order WHERE status='PENDING_PAYMENT'")).isEqualTo(1);
        } finally { jdbc.execute("DROP TRIGGER reject_payment_test"); }
    }

    @RepeatedTest(10)
    void concurrentOrdersCompeteForLastCopy() throws Exception {
        order(102,1);
        var results = concurrent(101,102);
        assertThat(results.stream().filter(PaymentResult::success).count()).isEqualTo(1);
        assertThat(number("SELECT available_quantity FROM game_inventory WHERE game_id=1")).isZero();
        assertThat(number("SELECT COUNT(*) FROM rental_order WHERE status='PENDING_SHIPMENT'")).isEqualTo(1);
        assertThat(number("SELECT COUNT(*) FROM payment_record WHERE status='FAILED'")).isEqualTo(1);
    }

    @RepeatedTest(10)
    void simultaneousSameOrderRequestsDeductOnlyOnce() throws Exception {
        assertThat(concurrent(101,101)).allMatch(PaymentResult::success);
        assertThat(number("SELECT available_quantity FROM game_inventory WHERE game_id=1")).isZero();
        assertThat(number("SELECT COUNT(*) FROM payment_record")).isEqualTo(1);
        assertThat(number("SELECT COUNT(*) FROM order_status_history")).isEqualTo(1);
    }

    java.util.List<PaymentResult> concurrent(long first, long second) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try {
            var futures = new java.util.ArrayList<Future<PaymentResult>>();
            for (long id : new long[]{first,second}) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("start timeout");
                    return payment.pay(7,id,"joylink-order-" + id);
                }));
            }
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            return java.util.List.of(futures.get(0).get(20, TimeUnit.SECONDS), futures.get(1).get(20, TimeUnit.SECONDS));
        } finally { pool.shutdownNow(); pool.awaitTermination(10, TimeUnit.SECONDS); }
    }

    @Test
    void pagesAreBoundedStableAndOwnerScoped() {
        for (int i=102;i<=112;i++) order(i,1);
        var first = orders.list(7,1,10);
        var second = orders.list(7,2,10);
        assertThat(first.total()).isEqualTo(12);
        assertThat(first.items()).hasSize(10);
        assertThat(second.items()).hasSize(2);
        assertThat(first.items()).extracting("id").doesNotContainAnyElementsOf(
                second.items().stream().map(x -> (Object)x.id()).toList());
        assertThat(orders.list(8,1,10).items()).isEmpty();
    }
}
