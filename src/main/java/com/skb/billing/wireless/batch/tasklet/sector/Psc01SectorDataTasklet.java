package com.skb.billing.wireless.batch.tasklet.sector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skb.billing.wireless.domain.model.PreData;
import com.skb.billing.wireless.infra.mybatis.mapper.BillDataMapper;
import com.skb.billing.wireless.infra.mybatis.mapper.MicropayDetailMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PSC01 섹터 데이터 생성 Tasklet
 * 소액결제 정보를 ZINV_TMTH_BILL 테이블에 JSON 형태로 저장
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Psc01SectorDataTasklet {

    private final MicropayDetailMapper micropayDetailMapper;
    private final BillDataMapper billDataMapper;
    private final ObjectMapper objectMapper;

    private static final int MAX_MICROPAY_COUNT = 95; // 95건 초과 여부 기준

    /**
     * PSC01 섹터 데이터 생성 및 저장
     *
     * @param preData 사전 데이터
     * @param sector 섹터 정보
     * @param sectorDetails 섹터 상세 정보
     */
    public void generateAndSave(PreData preData, Map<String, Object> sector, List<Map<String, Object>> sectorDetails) {
        try {
            log.info("PSC01 섹터 데이터 생성 시작 - acntNum: {}", preData.getAcntNum());

            // 1. INV_DT 추출 (청구년월)
            String invDt = extractInvDt(preData);
            log.debug("청구년월 - invDt: {}, acntNum: {}", invDt, preData.getAcntNum());

            // 2. 소액결제 내역 조회
            List<Map<String, Object>> micropayDetails = micropayDetailMapper.selectMicropayDetails(
                    invDt, preData.getAcntNum());

            log.info("조회된 소액결제 내역 개수: {} - acntNum: {}", micropayDetails.size(), preData.getAcntNum());

            // 3. 소액결제 건수 조회
            int micropayCount = micropayDetailMapper.countMicropayDetails(invDt, preData.getAcntNum());

            // 4. PSC01 섹터 데이터 빌드
            Map<String, Object> psc01Data = buildPsc01Data(preData, sectorDetails, micropayDetails, micropayCount);

            // 5. JSON 변환
            String jsonData = objectMapper.writeValueAsString(psc01Data);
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

            log.info("PSC01 섹터 데이터 저장 완료 - acntNum: {}, sectorCd: {}, serNum: {}, insertCount: {}",
                    preData.getAcntNum(), sectorCd, serNum, insertCount);

        } catch (Exception e) {
            log.error("PSC01 섹터 데이터 생성 중 오류 발생 - acntNum: {}, error: {}",
                    preData.getAcntNum(), e.getMessage(), e);
            throw new RuntimeException("PSC01 섹터 데이터 생성 실패", e);
        }
    }

    /**
     * PSC01 섹터 데이터 빌드
     *
     * @param preData 사전 데이터
     * @param sectorDetails 섹터 상세 정보
     * @param micropayDetails 소액결제 내역 리스트
     * @param micropayCount 소액결제 건수
     * @return PSC01 섹터 JSON 데이터
     */
    private Map<String, Object> buildPsc01Data(PreData preData, List<Map<String, Object>> sectorDetails,
                                                List<Map<String, Object>> micropayDetails, int micropayCount) {
        // LinkedHashMap을 사용하여 삽입 순서 유지
        Map<String, Object> jsonData = new LinkedHashMap<>();

        // PSC01 섹터 필드 하드코딩 매핑
        // PreData attributes are in UPPERCASE format from MyBatis

        // 95건 초과 여부 (Y/N)
        String recCntOvrYn = micropayCount > MAX_MICROPAY_COUNT ? "Y" : "N";
        jsonData.put("rec_cnt_ovr_yn", recCntOvrYn);

        // 소액결제 서비스 건수
        jsonData.put("samt_stl_svc_cnt", String.valueOf(micropayCount));

        // 소액결제 내역 배열 생성
        List<Map<String, Object>> micropayItemList = buildMicropayItemArray(micropayDetails);
        jsonData.put("micropay_items", micropayItemList);

        log.debug("PSC01 데이터 매핑 완료 - 95건 초과 여부: {}, 서비스 건수: {}, 내역 개수: {}",
                recCntOvrYn, micropayCount, micropayItemList.size());

        return jsonData;
    }

    /**
     * 소액결제 내역 배열 생성
     *
     * @param micropayDetails 소액결제 내역 리스트
     * @return 소액결제 내역 배열
     */
    private List<Map<String, Object>> buildMicropayItemArray(List<Map<String, Object>> micropayDetails) {
        List<Map<String, Object>> micropayItemArray = new ArrayList<>();

        for (Map<String, Object> detail : micropayDetails) {
            // LinkedHashMap을 사용하여 삽입 순서 유지
            Map<String, Object> item = new LinkedHashMap<>();

            // MyBatis에서 조회한 데이터는 UPPERCASE 키 형식
            item.put("svc_cd", detail.get("SVCCD"));
            item.put("svc_num", detail.get("SVCNUM"));
            item.put("svc_mgmt_num", detail.get("SVCMGMTNUM"));
            item.put("wless_cntnts_incld_yn", detail.get("WLESSCNTNTSINCLDYN"));
            item.put("settl_dtm", detail.get("SETTLDTM"));
            item.put("settl_amt", detail.get("SETTLAMT"));
            item.put("samt_stl_svc_nm", detail.get("SAMTSTLSVCNM"));
            item.put("samt_stl_use_svc_phon_num", detail.get("SAMTSTLUSESVCPHONNUM"));
            item.put("svc_co_nm", detail.get("SVCCONM"));
            item.put("rl_selr_nm", detail.get("RLSELRNM"));
            item.put("rl_selr_cntc_num", detail.get("RLSELRCNTCNUM"));
            item.put("samt_stl_cl_nm", detail.get("SAMTSTLCLNM"));
            item.put("samt_stl_typ_cl_nm", detail.get("SAMTSTLTYPCLNM"));
            item.put("proxy_co_nm", detail.get("PROXYCONM"));
            item.put("cust_cntr_num", detail.get("CUSTCNTRNUM"));
            item.put("svc_home_pg", detail.get("SVCHOMEPG"));

            micropayItemArray.add(item);
        }

        return micropayItemArray;
    }

    /**
     * PreData에서 INV_DT 추출
     *
     * @param preData 사전 데이터
     * @return 청구년월 (8자리)
     */
    private String extractInvDt(PreData preData) {
        // BILL_STA_DT에서 년월 추출 (YYYYMMDD -> YYYYMM31)
        String billStaDt = (String) preData.getAttributes().get("BILLSTADT");
        if (billStaDt != null && billStaDt.length() >= 6) {
            return billStaDt.substring(0, 6) + "31"; // 예: 20251031
        }
        return "20251031"; // 기본값
    }
}
