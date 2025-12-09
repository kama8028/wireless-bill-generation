package com.skb.billing.wireless.batch.tasklet;

import com.skb.billing.wireless.common.context.PreDataContextHolder;
import com.skb.billing.wireless.domain.model.PreData;
import com.skb.billing.wireless.infra.mybatis.mapper.InvoiceDataMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 2: ZINV_SVC_INV_SPC 데이터 병합 Tasklet
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceDataTasklet implements Tasklet {

    private final InvoiceDataMapper invoiceDataMapper;
    private final PreDataContextHolder contextHolder;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("========== Step 2: ZINV_SVC_INV_SPC 데이터 병합 시작 ==========");

        // 1. MyBatis로 전체 청구 데이터 조회
        List<Map<String, Object>> invoiceDataList = invoiceDataMapper.selectAll();
        log.info("조회된 청구 데이터 건수: {}", invoiceDataList.size());

        int mergedCount = 0;
        int notFoundCount = 0;

        // 2. 각 청구 데이터를 PreData에 병합
        for (Map<String, Object> invoiceData : invoiceDataList) {
            // 디버깅: Map의 키 확인
            log.debug("청구 데이터 키: {}", invoiceData.keySet());
            log.debug("청구 데이터: {}", invoiceData);

            String acntNum = getMapValue(invoiceData, "acntNum", "ACNTNUM");
            log.debug("추출된 acntNum: {}", acntNum);

            // PK 제외한 나머지 데이터 추출
            Map<String, Object> attributes = new HashMap<>(invoiceData);
            attributes.remove("invDt");
            attributes.remove("acntNum");
            attributes.remove("INVDT");
            attributes.remove("ACNTNUM");

            // 기존 PreData 조회 (계정번호로 매칭)
            boolean found = false;
            for (PreData preData : contextHolder.getAll()) {
                log.debug("비교 - PreData acntNum: {} vs Invoice acntNum: {}", preData.getAcntNum(), acntNum);
                if (preData.getAcntNum() != null && preData.getAcntNum().equals(acntNum)) {
                    // 청구 데이터 병합
                    PreData mergedPreData = preData.mergeInvoiceData(attributes);
                    contextHolder.update(mergedPreData);
                    mergedCount++;
                    found = true;
                    break;
                }
            }

            if (!found) {
                log.warn("PreData not found for acntNum: {}", acntNum);
                notFoundCount++;
            }
        }

        log.info("병합 완료: {} 건, 미존재: {} 건", mergedCount, notFoundCount);
        log.info("========== Step 2: ZINV_SVC_INV_SPC 데이터 병합 완료 ==========");

        return RepeatStatus.FINISHED;
    }

    /**
     * Map에서 값 추출 (camelCase 또는 소문자 키 모두 지원)
     */
    private String getMapValue(Map<String, Object> map, String camelKey, String lowerKey) {
        Object value = map.get(camelKey);
        if (value == null) {
            value = map.get(lowerKey);
        }
        if (value == null) {
            value = map.get(lowerKey.toUpperCase());
        }
        return value != null ? value.toString() : null;
    }
}
