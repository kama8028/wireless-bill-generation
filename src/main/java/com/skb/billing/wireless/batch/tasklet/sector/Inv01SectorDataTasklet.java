package com.skb.billing.wireless.batch.tasklet.sector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skb.billing.wireless.domain.model.PreData;
import com.skb.billing.wireless.infra.mybatis.mapper.BillDataMapper;
import com.skb.billing.wireless.infra.mybatis.mapper.BillItemInvoiceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * INV01 섹터 데이터 생성 Tasklet
 * 청구금액 정보를 ZINV_TMTH_BILL 테이블에 JSON 형태로 저장
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Inv01SectorDataTasklet {

    private final BillItemInvoiceMapper billItemInvoiceMapper;
    private final BillDataMapper billDataMapper;
    private final ObjectMapper objectMapper;

    /**
     * INV01 섹터 데이터 생성 및 저장
     *
     * @param preData 사전 데이터
     * @param sector 섹터 정보
     * @param sectorDetails 섹터 상세 정보
     */
    public void generateAndSave(PreData preData, Map<String, Object> sector, List<Map<String, Object>> sectorDetails) {
        try {
            log.info("INV01 섹터 데이터 생성 시작 - acntNum: {}", preData.getAcntNum());

            // 1. PreData에서 세금 출력 여부 확인
            String taxPrtYn = (String) preData.getAttributes().get("TAXPRTYN");
            log.debug("세금 출력 여부 - taxPrtYn: {}, acntNum: {}", taxPrtYn, preData.getAcntNum());

            // 2. INV_DT 추출 (청구년월)
            String invDt = extractInvDt(preData);
            log.debug("청구년월 - invDt: {}, acntNum: {}", invDt, preData.getAcntNum());

            // 3. 세금 출력 여부에 따라 청구 항목 조회
            List<Map<String, Object>> billItems;
            if ("Y".equals(taxPrtYn)) {
                log.debug("세금 포함 청구 항목 조회 - acntNum: {}", preData.getAcntNum());
                billItems = billItemInvoiceMapper.selectBillItemsWithTax(invDt, preData.getAcntNum());
            } else {
                log.debug("세금 제외 청구 항목 조회 - acntNum: {}", preData.getAcntNum());
                billItems = billItemInvoiceMapper.selectBillItemsWithoutTax(invDt, preData.getAcntNum());
            }

            log.info("조회된 청구 항목 개수: {} - acntNum: {}", billItems.size(), preData.getAcntNum());

            // 4. INV01 섹터 데이터 빌드
            Map<String, Object> inv01Data = buildInv01Data(preData, sectorDetails, billItems);

            // 5. JSON 변환
            String jsonData = objectMapper.writeValueAsString(inv01Data);
            log.debug("생성된 JSON 데이터: {}", jsonData);

            // 6. DB 저장
            String sectorCd = (String) sector.get("sectorCd");
            Integer serNum = 1; // 섹터당 1건

            int insertCount = billDataMapper.insertBillData(
                    preData.getAcntNum(),
                    sectorCd,
                    serNum,
                    preData.getBillOperNum(),
                    jsonData
            );

            log.info("INV01 섹터 데이터 저장 완료 - acntNum: {}, sectorCd: {}, serNum: {}, insertCount: {}",
                    preData.getAcntNum(), sectorCd, serNum, insertCount);

        } catch (Exception e) {
            log.error("INV01 섹터 데이터 생성 중 오류 발생 - acntNum: {}, error: {}",
                    preData.getAcntNum(), e.getMessage(), e);
            throw new RuntimeException("INV01 섹터 데이터 생성 실패", e);
        }
    }

    /**
     * INV01 섹터 데이터 빌드
     *
     * @param preData 사전 데이터
     * @param sectorDetails 섹터 상세 정보
     * @param billItems 청구 항목 리스트
     * @return INV01 섹터 JSON 데이터
     */
    private Map<String, Object> buildInv01Data(PreData preData, List<Map<String, Object>> sectorDetails,
                                                List<Map<String, Object>> billItems) {
        // LinkedHashMap을 사용하여 삽입 순서 유지
        Map<String, Object> jsonData = new LinkedHashMap<>();

        // INV01 섹터 필드 하드코딩 매핑
        // PreData attributes are in UPPERCASE format from MyBatis

        // ZINV_SVC_INV_SPC에서 가져온 세금 관련 정보 (최상위 레벨) - 먼저 추가
        if (!billItems.isEmpty()) {
            Map<String, Object> firstItem = billItems.get(0);
            jsonData.put("surtax_exl_amt", firstItem.get("SURTAXEXLAMT"));
            jsonData.put("sply_prc_amt", firstItem.get("SPLYPRCAMT"));
            jsonData.put("surtax_amt", firstItem.get("SURTAXAMT"));
        }

        // 청구 항목 배열 생성 - 나중에 추가
        List<Map<String, Object>> billItemList = buildBillItemArray(billItems);
        jsonData.put("bill_items", billItemList);

        // TODO: 필요한 필드 추가
        // 비즈니스 로직이 필요한 경우 여기서 처리

        return jsonData;
    }

    /**
     * 청구 항목 배열 생성
     *
     * @param billItems 청구 항목 리스트
     * @return 청구 항목 배열
     */
    private List<Map<String, Object>> buildBillItemArray(List<Map<String, Object>> billItems) {
        List<Map<String, Object>> billItemArray = new ArrayList<>();

        for (Map<String, Object> billItem : billItems) {
            // LinkedHashMap을 사용하여 삽입 순서 유지
            Map<String, Object> item = new LinkedHashMap<>();

            // MyBatis에서 조회한 데이터는 UPPERCASE 키 형식
            item.put("lcl_cd", billItem.get("LCLCD"));
            item.put("mcl_cd", billItem.get("MCLCD"));
            item.put("bill_itm_cd", billItem.get("BILLITMCD"));
            item.put("bill_itm_amt", billItem.get("BILLITMAMT"));

            billItemArray.add(item);
        }

        return billItemArray;
    }

    /**
     * PreData에서 INV_DT 추출
     *
     * @param preData 사전 데이터
     * @return 청구년월 (8자리)
     */
    private String extractInvDt(PreData preData) {
        // BILL_STA_DT에서 년월 추출 (YYYYMMDD -> YYYYMM)
        String billStaDt = (String) preData.getAttributes().get("BILLSTADT");
        if (billStaDt != null && billStaDt.length() >= 6) {
            return billStaDt.substring(0, 6) + "31"; // 예: 20251031
        }
        return "20251031"; // 기본값
    }

    /**
     * PreData에서 값 추출 헬퍼 메서드
     *
     * @param preData 사전 데이터
     * @param key 키
     * @return 값
     */
    private Object getAttributeValue(PreData preData, String key) {
        return preData.getAttributes().get(key);
    }
}
