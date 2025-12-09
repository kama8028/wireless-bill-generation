package com.skb.billing.wireless.batch.tasklet.sector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skb.billing.wireless.domain.model.PreData;
import com.skb.billing.wireless.infra.mybatis.mapper.BillDataMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * COM01 섹터 데이터 생성 Tasklet
 * 공통정보 섹터 데이터를 ZINV_TMTH_BILL에 INSERT
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Com01SectorDataTasklet {

    private final BillDataMapper billDataMapper;
    private final ObjectMapper objectMapper;

    /**
     * COM01 섹터 데이터 생성 및 저장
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

            log.info("COM01 섹터 데이터 생성 시작 - acntNum: {}, sectorCd: {}, sectorNm: {}",
                    preData.getAcntNum(), sectorCd, sectorNm);

            // PreData attributes 확인
            Map<String, Object> attributes = preData.getAttributes();
            log.info("★★★ PreData attributes 키 목록: {}", attributes.keySet());

            // 1. COM01 섹터 데이터 매핑 (하드코딩)
            Map<String, Object> billJsonData = buildCom01Data(preData, sectorDetails);

            log.debug("생성된 JSON 데이터: {}", billJsonData);

            // 2. JSON 문자열로 변환
            String billDataJson = objectMapper.writeValueAsString(billJsonData);

            // 3. ZINV_TMTH_BILL 테이블에 INSERT
            int insertCount = billDataMapper.insertBillData(
                    preData.getAcntNum(),          // ACNT_NUM
                    sectorCd.toUpperCase(),        // SECT_CL_CD (COM01 -> COM01)
                    1,                             // SER_NUM (고정값 1)
                    preData.getBillOperNum(),      // BILL_OPER_NUM
                    billDataJson                   // BILL_DATA (JSON)
            );

            if (insertCount > 0) {
                log.info("COM01 섹터 데이터 저장 완료 - acntNum: {}, sectorCd: {}, 데이터 개수: {}",
                        preData.getAcntNum(), sectorCd, billJsonData.size());
            } else {
                log.warn("COM01 섹터 데이터 저장 실패 - acntNum: {}, sectorCd: {}",
                        preData.getAcntNum(), sectorCd);
            }

        } catch (Exception e) {
            log.error("COM01 섹터 데이터 생성 중 오류 발생 - acntNum: {}", preData.getAcntNum(), e);
            throw new RuntimeException("COM01 섹터 데이터 생성 실패", e);
        }
    }

    /**
     * COM01 섹터 데이터 생성 (하드코딩 매핑)
     * PreData에서 필요한 필드를 직접 추출하여 JSON 구조 생성
     *
     * @param preData 청구서 사전 데이터
     * @param sectorDetails 섹터 상세 목록 (구조 참고용)
     * @return JSON으로 변환될 Map 데이터
     */
    private Map<String, Object> buildCom01Data(
            PreData preData,
            List<Map<String, Object>> sectorDetails
    ) {
        // LinkedHashMap을 사용하여 삽입 순서 유지
        Map<String, Object> jsonData = new LinkedHashMap<>();

        // PreData attributes 확인
        Map<String, Object> attributes = preData.getAttributes();
        log.info("PreData attributes 키 목록: {}", attributes.keySet());
        log.debug("PreData attributes 전체: {}", attributes);

        // COM01 섹터 필드 하드코딩 매핑
        // 예시: 고객명, 요금제명, 청구시작일, 청구종료일 등

        // PreData attributes are in UPPERCASE format from MyBatis
        jsonData.put("rep_svc_num", getAttributeValue(preData, "REPSVCNUM"));
        jsonData.put("rep_svc_mgmt_num", getAttributeValue(preData, "REPSVCMGMTNUM"));
        jsonData.put("cust_nm", getAttributeValue(preData, "CUSTNM"));
        jsonData.put("price_plan_nam", getAttributeValue(preData, "PRICEPLANNAM"));
        jsonData.put("bill_sta_dt", getAttributeValue(preData, "BILLSTADT"));
        jsonData.put("bill_end_dt", getAttributeValue(preData, "BILLENDDT"));
        jsonData.put("doc_dt", getAttributeValue(preData, "DOCDT"));
        jsonData.put("pay_due_dt", getAttributeValue(preData, "PAYDUEDT"));
        jsonData.put("svc_cnt", getAttributeValue(preData, "SVCCNT"));
        jsonData.put("svc_cd", getAttributeValue(preData, "SVCCD"));


        // TODO: 필요한 필드 추가
        // 비즈니스 로직이 필요한 경우 여기서 처리

        log.debug("COM01 데이터 매핑 완료 - 필드 개수: {}", jsonData.size());
        log.debug("COM01 매핑 결과: {}", jsonData);

        return jsonData;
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

    /**
     * PreData에서 key에 해당하는 값 추출 (대소문자 무시 검색용)
     *
     * @param preData PreData 객체
     * @param key 추출할 키
     * @return 추출된 값
     */
    private Object extractValueFromPreData(PreData preData, String key) {
        // 1. PreData의 직접 필드 확인
        switch (key.toLowerCase()) {
            case "billopercyclcd":
            case "bill_oper_cycl_cd":
                return preData.getBillOperCyclCd();
            case "acntnum":
            case "acnt_num":
                return preData.getAcntNum();
            case "billopernum":
            case "bill_oper_num":
                return preData.getBillOperNum();
        }

        // 2. attributes Map에서 확인 (대소문자 무시)
        Map<String, Object> attributes = preData.getAttributes();

        // 원본 키로 찾기
        Object value = attributes.get(key);
        if (value != null) {
            return value;
        }

        // camelCase로 변환하여 찾기
        String camelCaseKey = toCamelCase(key);
        value = attributes.get(camelCaseKey);
        if (value != null) {
            return value;
        }

        // 대소문자 무시하고 찾기
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            if (entry.getKey() != null &&
                (entry.getKey().equalsIgnoreCase(key) || entry.getKey().equalsIgnoreCase(camelCaseKey))) {
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * FIELD_CD를 camelCase로 변환
     * 예: CUST_NM -> custNm, REP_SVC_NUM -> repSvcNum
     */
    private String toCamelCase(String fieldCd) {
        if (fieldCd == null || fieldCd.isEmpty()) {
            return fieldCd;
        }

        String[] parts = fieldCd.toLowerCase().split("_");
        StringBuilder result = new StringBuilder(parts[0]);

        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                result.append(Character.toUpperCase(parts[i].charAt(0)));
                if (parts[i].length() > 1) {
                    result.append(parts[i].substring(1));
                }
            }
        }

        return result.toString();
    }
}
