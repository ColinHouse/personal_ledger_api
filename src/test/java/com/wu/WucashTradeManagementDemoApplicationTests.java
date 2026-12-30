package com.wu;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// .env がない環境でも起動できるように、テスト用の値を渡す
@SpringBootTest(properties = "JWT_SECRET=only-for-test-only-for-test-only-for-test")
class WucashTradeManagementDemoApplicationTests {

    @Test
    void contextLoads() {
    }

}
