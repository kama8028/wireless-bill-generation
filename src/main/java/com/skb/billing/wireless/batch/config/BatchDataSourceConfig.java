package com.skb.billing.wireless.batch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Batch 트랜잭션 설정
 * JPA 대신 JDBC 트랜잭션 매니저를 사용하여 Oracle SERIALIZABLE 이슈 해결
 */
@Configuration
public class BatchDataSourceConfig {

    /**
     * Batch용 JDBC 트랜잭션 매니저
     * Oracle 기본 격리 수준(READ_COMMITTED) 유지
     */
    @Primary
    @Bean(name = "transactionManager")
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
