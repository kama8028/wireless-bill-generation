package com.skb.billing.wireless;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 무선청구서 정발행 시스템 메인 애플리케이션
 */
@SpringBootApplication
public class WirelessBillGenerationApplication {

    public static void main(String[] args) {
        SpringApplication.run(WirelessBillGenerationApplication.class, args);
    }
}
