package com.skb.billing.wireless.batch.tasklet.sector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skb.billing.wireless.domain.model.PreData;
import com.skb.billing.wireless.infra.mybatis.mapper.BillDataMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PAY01 섹터 데이터 생성 Tasklet
 * 입금전용계좌 섹터 데이터를 ZINV_TMTH_BILL에 INSERT
 * PARENT_SEQUENCE를 이용한 배열 구조 처리
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Pay01SectorDataTasklet {

    private final BillDataMapper billDataMapper;
    private final ObjectMapper objectMapper;

    /**
     * PAY01 섹터 데이터 생성 및 저장
     *
     * @param preData 청구서 사전 데이터
     * @param sector 섹터 정보
     * @param sectorDetails 섹터 상세 목록
     */
    public void generateAndSave(
            PreData preData,
            Map<String, Object> sector,
            List<Map<String, Object>> sectorDetails
    ) {
        try {
            String sectorCd = (String) sector.get("sectorCd");
            String sectorNm = (String) sector.get("sectorNm");

            log.info("PAY01 섹터 데이터 생성 시작 - acntNum: {}, sectorCd: {}, sectorNm: {}",
                    preData.getAcntNum(), sectorCd, sectorNm);

            // 1. PAY01 섹터 데이터 매핑 (하드코딩 + 배열 처리)
            Map<String, Object> billJsonData = buildPay01Data(preData, sectorDetails);

            log.debug("생성된 JSON 데이터: {}", billJsonData);

            // 2. JSON 문자열로 변환
            String billDataJson = objectMapper.writeValueAsString(billJsonData);

            // 3. ZINV_TMTH_BILL 테이블에 INSERT
            int insertCount = billDataMapper.insertBillData(
                    preData.getAcntNum(),          // ACNT_NUM
                    sectorCd.toUpperCase(),        // SECT_CL_CD (PAY01 -> PAY01)
                    1,                             // SER_NUM (고정값 1)
                    preData.getBillOperNum(),      // BILL_OPER_NUM
                    billDataJson                   // BILL_DATA (JSON)
            );

            if (insertCount > 0) {
                log.info("PAY01 섹터 데이터 저장 완료 - acntNum: {}, sectorCd: {}, 데이터 개수: {}",
                        preData.getAcntNum(), sectorCd, billJsonData.size());
            } else {
                log.warn("PAY01 섹터 데이터 저장 실패 - acntNum: {}, sectorCd: {}",
                        preData.getAcntNum(), sectorCd);
            }

        } catch (Exception e) {
            log.error("PAY01 섹터 데이터 생성 중 오류 발생 - acntNum: {}", preData.getAcntNum(), e);
            throw new RuntimeException("PAY01 섹터 데이터 생성 실패", e);
        }
    }

    /**
     * PAY01 섹터 데이터 생성 (하드코딩 매핑 + 배열 처리)
     * dpst_items 배열에 dpst_nm, dpst_num을 포함하는 구조 생성
     *
     * @param preData 청구서 사전 데이터
     * @param sectorDetails 섹터 상세 목록
     * @return JSON으로 변환될 Map 데이터
     */
    private Map<String, Object> buildPay01Data(
            PreData preData,
            List<Map<String, Object>> sectorDetails
    ) {
        // LinkedHashMap을 사용하여 삽입 순서 유지
        Map<String, Object> jsonData = new LinkedHashMap<>();

        // PAY01 섹터 배열 구조 하드코딩
        // dpst_items 배열 생성
        List<Map<String, Object>> dpstItems = buildDpstItemsArray(preData);
        jsonData.put("dpst_items", dpstItems);

        log.debug("PAY01 데이터 매핑 완료 - dpst_items 배열 크기: {}", dpstItems.size());

        return jsonData;
    }

    /**
     * dpst_items 배열 생성
     * PreData에서 dpst_nm, dpst_num 값을 추출하여 배열 구성
     *
     * @param preData 청구서 사전 데이터
     * @return dpst_items 배열
     */
    private List<Map<String, Object>> buildDpstItemsArray(PreData preData) {
        List<Map<String, Object>> dpstItems = new ArrayList<>();

        // PreData attributes 확인
        Map<String, Object> attributes = preData.getAttributes();
        log.info("PreData attributes 키 목록: {}", attributes.keySet());
        log.debug("PreData attributes 전체: {}", attributes);

        // PreData에서 dpst_nm, dpst_num 추출
        // PreData attributes are in UPPERCASE format from MyBatis
        Object dpstNmValue = getAttributeValue(preData, "DPSTNM");
        Object dpstNumValue = getAttributeValue(preData, "DPSTNUM");

        log.debug("dpstNm 값: {}, dpstNum 값: {}", dpstNmValue, dpstNumValue);

        // 값이 리스트인 경우 (여러 계좌)
        if (dpstNmValue instanceof List && dpstNumValue instanceof List) {
            List<?> dpstNmList = (List<?>) dpstNmValue;
            List<?> dpstNumList = (List<?>) dpstNumValue;

            int size = Math.min(dpstNmList.size(), dpstNumList.size());

            for (int i = 0; i < size; i++) {
                // LinkedHashMap을 사용하여 삽입 순서 유지
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("dpst_nm", dpstNmList.get(i));
                item.put("dpst_num", dpstNumList.get(i));
                dpstItems.add(item);
            }

            log.debug("배열 형태 데이터 처리 - dpst_items 개수: {}", size);

        } else {
            // 값이 단일 값인 경우 (하나의 계좌)
            // LinkedHashMap을 사용하여 삽입 순서 유지
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("dpst_nm", dpstNmValue);
            item.put("dpst_num", dpstNumValue);
            dpstItems.add(item);

            log.debug("단일 값 데이터 처리 - dpst_items 개수: 1");
        }

        return dpstItems;
    }

    /**
     * PreData의 attributes에서 값 추출
     *
     * @param preData PreData 객체
     * @param key 추출할 키 (camelCase)
     * @return 추출된 값
     */
    private Object getAttributeValue(PreData preData, String key) {
        return preData.getAttributes().get(key);
    }
}
