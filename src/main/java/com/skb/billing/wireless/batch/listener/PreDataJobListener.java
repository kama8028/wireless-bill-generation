package com.skb.billing.wireless.batch.listener;

import com.skb.billing.wireless.common.context.PreDataContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

/**
 * Job 실행 전/후 처리 Listener
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PreDataJobListener implements JobExecutionListener {

    private final PreDataContextHolder contextHolder;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("========================================");
        log.info("무선청구서 정발행 Job 시작");
        log.info("========================================");

        // PreDataContextHolder 초기화
        contextHolder.clear();
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("========================================");
        log.info("무선청구서 정발행 Job 종료");
        log.info("최종 PreData 건수: {}", contextHolder.size());
        log.info("Job 상태: {}", jobExecution.getStatus());
        log.info("========================================");
    }
}
