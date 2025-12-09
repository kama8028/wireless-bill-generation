package com.skb.billing.wireless.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * Job 실행 시 타임스탬프 파라미터를 자동으로 추가하여
 * 매번 새로운 Job 인스턴스로 실행되도록 함
 */
@Configuration
public class JobParameterConfig implements ApplicationRunner {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job wirelessBillGenerationJob;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 타임스탬프를 파라미터로 추가하여 매번 새로운 Job 인스턴스 생성
        JobParameters jobParameters = new JobParametersBuilder()
            .addString("runDateTime", LocalDateTime.now().toString())
            .toJobParameters();

        jobLauncher.run(wirelessBillGenerationJob, jobParameters);
    }
}
