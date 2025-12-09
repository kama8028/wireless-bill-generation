package com.skb.billing.wireless.batch.tasklet;

import com.skb.billing.wireless.common.context.PreDataContextHolder;
import com.skb.billing.wireless.domain.model.PreData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Step 3: 청구서 발송 제외 대상 확인 Tasklet
 * bill-generation-management의 evaluate API를 호출하여
 * 각 계정이 청구서 발송 제외 대상인지 확인
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BillSendExclusionCheckTasklet implements Tasklet {

    private final PreDataContextHolder contextHolder;
    private final RestTemplate restTemplate;

    @Value("${bill.management.api.url:http://localhost:8080}")
    private String billManagementApiUrl;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("========== Step 3: 청구서 발송 제외 대상 확인 시작 ==========");

        int totalCount = 0;
        int excludedCount = 0;
        int includedCount = 0;
        int errorCount = 0;

        // 모든 PreData를 순회하며 발송 제외 대상 확인
        for (PreData preData : contextHolder.getAll()) {
            totalCount++;

            try {
                log.debug("계정 확인 시작 - acntNum: {}, billOperNum: {}",
                    preData.getAcntNum(), preData.getBillOperNum());

                // evaluate API 호출
                boolean isExcluded = callEvaluateApi(preData);

                if (isExcluded) {
                    // 발송 제외 대상
                    excludedCount++;
                    preData.putAttribute("billSendExcluded", true);
                    log.info("청구서 발송 제외 대상 - acntNum: {}", preData.getAcntNum());
                } else {
                    // 발송 대상
                    includedCount++;
                    preData.putAttribute("billSendExcluded", false);
                    log.debug("청구서 발송 대상 - acntNum: {}", preData.getAcntNum());
                }

                // 업데이트
                contextHolder.update(preData);

            } catch (Exception e) {
                errorCount++;
                log.error("청구서 발송 제외 대상 확인 중 오류 발생 - acntNum: {}",
                    preData.getAcntNum(), e);
                // 오류 발생 시 기본적으로 발송 대상으로 처리
                preData.putAttribute("billSendExcluded", false);
                contextHolder.update(preData);
            }
        }

        log.info("========== Step 3: 청구서 발송 제외 대상 확인 완료 ==========");
        log.info("전체: {} 건, 발송 제외: {} 건, 발송 대상: {} 건, 오류: {} 건",
            totalCount, excludedCount, includedCount, errorCount);

        return RepeatStatus.FINISHED;
    }

    /**
     * bill-generation-management의 evaluate API 호출
     *
     * @param preData 평가할 PreData
     * @return true: 발송 제외, false: 발송 대상
     */
    private boolean callEvaluateApi(PreData preData) {
        String url = billManagementApiUrl + "/api/v1/bill-output-conditions/evaluate";

        // 요청 데이터 구성
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("billStdDivCd", "01"); // 청구서발송제외대상관리
        requestBody.put("preData", preData);

        // HTTP 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            // API 호출
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Object shouldOutput = responseBody.get("shouldOutput");

                // shouldOutput이 true면 발송 제외 대상
                return shouldOutput != null && (Boolean) shouldOutput;
            }

            log.warn("evaluate API 응답 오류 - acntNum: {}, status: {}",
                preData.getAcntNum(), response.getStatusCode());
            return false;

        } catch (Exception e) {
            log.error("evaluate API 호출 실패 - acntNum: {}", preData.getAcntNum(), e);
            throw e;
        }
    }
}
