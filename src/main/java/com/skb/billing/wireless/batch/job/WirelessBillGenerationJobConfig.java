package com.skb.billing.wireless.batch.job;

import com.skb.billing.wireless.batch.listener.PreDataJobListener;
import com.skb.billing.wireless.batch.tasklet.BillPreTmpLoadTasklet;
import com.skb.billing.wireless.batch.tasklet.BillSectorEvaluationTasklet;
import com.skb.billing.wireless.batch.tasklet.BillSendExclusionCheckTasklet;
import com.skb.billing.wireless.batch.tasklet.InvoiceDataTasklet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 무선청구서 정발행 배치 Job 설정
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class WirelessBillGenerationJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    private final BillPreTmpLoadTasklet billPreTmpLoadTasklet;
    private final InvoiceDataTasklet invoiceDataTasklet;
    private final BillSendExclusionCheckTasklet billSendExclusionCheckTasklet;
    private final BillSectorEvaluationTasklet billSectorEvaluationTasklet;
    private final PreDataJobListener preDataJobListener;

    /**
     * 무선청구서 정발행 Job
     * 매번 실행 가능하도록 타임스탬프 파라미터 사용
     */
    @Bean
    public Job wirelessBillGenerationJob() {
        return new JobBuilder("wirelessBillGenerationJob", jobRepository)
            .listener(preDataJobListener)
            .start(step1LoadBillPreTmp())
            .next(step2MergeInvoiceData())
            .next(step3CheckBillSendExclusion())
            .next(step4EvaluateBillSectors())
            .preventRestart() // 재시작 방지
            .build();
    }

    /**
     * Step 1: ZINV_BILL_PRE_TMP 데이터 로드
     */
    @Bean
    public Step step1LoadBillPreTmp() {
        return new StepBuilder("step1LoadBillPreTmp", jobRepository)
            .tasklet(billPreTmpLoadTasklet, transactionManager)
            .build();
    }

    /**
     * Step 2: ZINV_SVC_INV_SPC 데이터 병합
     */
    @Bean
    public Step step2MergeInvoiceData() {
        return new StepBuilder("step2MergeInvoiceData", jobRepository)
            .tasklet(invoiceDataTasklet, transactionManager)
            .build();
    }

    /**
     * Step 3: 청구서 발송 제외 대상 확인
     */
    @Bean
    public Step step3CheckBillSendExclusion() {
        return new StepBuilder("step3CheckBillSendExclusion", jobRepository)
            .tasklet(billSendExclusionCheckTasklet, transactionManager)
            .build();
    }

    /**
     * Step 4: 청구서 섹터별 조건 평가
     */
    @Bean
    public Step step4EvaluateBillSectors() {
        return new StepBuilder("step4EvaluateBillSectors", jobRepository)
            .tasklet(billSectorEvaluationTasklet, transactionManager)
            .build();
    }
}
