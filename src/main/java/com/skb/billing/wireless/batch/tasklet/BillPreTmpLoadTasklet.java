package com.skb.billing.wireless.batch.tasklet;

import com.skb.billing.wireless.common.context.PreDataContextHolder;
import com.skb.billing.wireless.domain.model.PreData;
import com.skb.billing.wireless.infra.mybatis.mapper.BillPreTmpMapper;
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
 * Step 1: ZINV_BILL_PRE_TMP 데이터 로드 Tasklet
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BillPreTmpLoadTasklet implements Tasklet {

    private final BillPreTmpMapper billPreTmpMapper;
    private final PreDataContextHolder contextHolder;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("========== Step 1: ZINV_BILL_PRE_TMP 데이터 로드 시작 ==========");

        // 1. MyBatis로 전체 데이터 조회
        List<Map<String, Object>> dataList = billPreTmpMapper.selectAll();
        log.info("조회된 데이터 건수: {}", dataList.size());

        // 2. Map 데이터를 PreData로 변환하여 저장
        for (Map<String, Object> data : dataList) {
            // 디버깅: Map의 키 확인
            log.debug("조회된 데이터 키: {}", data.keySet());
            log.debug("조회된 데이터: {}", data);

            // PK 추출 (대소문자 모두 시도)
            String billOperCyclCd = getMapValue(data, "billOperCyclCd", "BILLOPERCYCLCD");
            String acntNum = getMapValue(data, "acntNum", "ACNTNUM");
            String billOperNum = getMapValue(data, "billOperNum", "BILLOPERNUM");

            log.debug("추출된 PK - billOperCyclCd: {}, acntNum: {}, billOperNum: {}",
                billOperCyclCd, acntNum, billOperNum);

            // attributes에 들어갈 데이터 (PK 제외)
            Map<String, Object> attributes = new HashMap<>(data);
            attributes.remove("billOperCyclCd");
            attributes.remove("acntNum");
            attributes.remove("billOperNum");
            attributes.remove("BILLOPERCYCLCD");
            attributes.remove("ACNTNUM");
            attributes.remove("BILLOPERNUM");

            // PreData 생성
            PreData preData = PreData.builder()
                .billOperCyclCd(billOperCyclCd)
                .acntNum(acntNum)
                .billOperNum(billOperNum)
                .attributes(attributes)
                .build();

            contextHolder.put(preData);
        }

        log.info("PreDataContextHolder 저장 완료: {} 건", contextHolder.size());
        log.info("========== Step 1: ZINV_BILL_PRE_TMP 데이터 로드 완료 ==========");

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
