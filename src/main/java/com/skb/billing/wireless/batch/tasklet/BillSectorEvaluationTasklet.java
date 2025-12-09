package com.skb.billing.wireless.batch.tasklet;

import com.skb.billing.wireless.batch.tasklet.sector.Com01SectorDataTasklet;
import com.skb.billing.wireless.batch.tasklet.sector.Pay01SectorDataTasklet;
import com.skb.billing.wireless.batch.tasklet.sector.Inv01SectorDataTasklet;
import com.skb.billing.wireless.batch.tasklet.sector.Psc01SectorDataTasklet;
import com.skb.billing.wireless.common.context.PreDataContextHolder;
import com.skb.billing.wireless.domain.model.PreData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 4: 청구서 섹터별 조건 평가 및 데이터 생성 Tasklet
 * bill-generation-management의 섹터 API를 호출하여
 * 각 계정의 섹터별 조건을 평가하고 데이터를 생성
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BillSectorEvaluationTasklet implements Tasklet {

    private final PreDataContextHolder contextHolder;
    private final RestTemplate restTemplate;
    private final Com01SectorDataTasklet com01SectorDataTasklet;
    private final Pay01SectorDataTasklet pay01SectorDataTasklet;
    private final Inv01SectorDataTasklet inv01SectorDataTasklet;
    private final Psc01SectorDataTasklet psc01SectorDataTasklet;

    @Value("${bill.management.api.url:http://localhost:8080}")
    private String billManagementApiUrl;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("========== Step 4: 청구서 섹터별 조건 평가 시작 ==========");

        int totalAccounts = 0;
        int excludedAccounts = 0;
        int processedAccounts = 0;
        int totalSectorsGenerated = 0;

        // 발송 대상인 계정만 처리
        for (PreData preData : contextHolder.getAll()) {
            totalAccounts++;

            // 발송 제외 대상은 스킵
            Boolean excluded = (Boolean) preData.getAttribute("billSendExcluded");
            if (excluded != null && excluded) {
                log.info("청구서 발송 제외 대상 스킵 - acntNum: {}", preData.getAcntNum());
                excludedAccounts++;
                continue;
            }

            try {
                log.info("섹터 평가 시작 - acntNum: {}, billOperCyclCd: {}",
                    preData.getAcntNum(), preData.getBillOperCyclCd());

                // 1. 청구서 생성용 섹터 조회 (출력 조건 평가 포함)
                List<Map<String, Object>> sectorsWithDetails = getSectorsForGeneration(
                    preData.getBillOperCyclCd(),
                    preData
                );

                log.info("조건을 만족하는 섹터 개수: {} - acntNum: {}",
                    sectorsWithDetails.size(), preData.getAcntNum());

                // 2. 각 섹터별로 데이터 생성
                for (Map<String, Object> sectorWithDetails : sectorsWithDetails) {
                    Map<String, Object> sector = (Map<String, Object>) sectorWithDetails.get("sector");
                    List<Map<String, Object>> details = (List<Map<String, Object>>) sectorWithDetails.get("details");

                    String ruleId = (String) sector.get("ruleId");
                    String sectorCd = (String) sector.get("sectorCd");
                    String sectorNm = (String) sector.get("sectorNm");
                    Integer priority = (Integer) sector.get("priority");

                    log.info("섹터 데이터 생성 시작 - ruleId: {}, sectorCd: {}, sectorNm: {}, priority: {}, 상세 개수: {}, acntNum: {}",
                        ruleId, sectorCd, sectorNm, priority, details.size(), preData.getAcntNum());

                    // 3. 섹터별 데이터 생성 로직 호출
                    try {
                        processSectorData(preData, sector, details, sectorCd);
                        totalSectorsGenerated++;
                        log.info("섹터 데이터 생성 완료 - sectorCd: {}, acntNum: {}", sectorCd, preData.getAcntNum());
                    } catch (Exception e) {
                        log.error("섹터 데이터 생성 실패 - sectorCd: {}, acntNum: {}", sectorCd, preData.getAcntNum(), e);
                    }
                }

                processedAccounts++;

            } catch (Exception e) {
                log.error("섹터 평가 중 오류 발생 - acntNum: {}", preData.getAcntNum(), e);
            }
        }

        log.info("========== Step 4: 청구서 섹터별 조건 평가 완료 ==========");
        log.info("전체: {} 건, 발송 제외: {} 건, 처리: {} 건, 생성된 섹터: {} 개",
            totalAccounts, excludedAccounts, processedAccounts, totalSectorsGenerated);

        return RepeatStatus.FINISHED;
    }

    /**
     * 섹터별 데이터 생성 처리
     * sectorCd에 따라 적절한 Tasklet 호출
     *
     * @param preData 청구서 사전 데이터
     * @param sector 섹터 정보
     * @param details 섹터 상세 목록
     * @param sectorCd 섹터 코드
     */
    private void processSectorData(
            PreData preData,
            Map<String, Object> sector,
            List<Map<String, Object>> details,
            String sectorCd
    ) {
        String upperSectorCd = sectorCd.toUpperCase();

        switch (upperSectorCd) {
            case "COM01":
                log.debug("COM01 섹터 처리 호출 - acntNum: {}", preData.getAcntNum());
                com01SectorDataTasklet.generateAndSave(preData, sector, details);
                break;

            case "PAY01":
                log.debug("PAY01 섹터 처리 호출 - acntNum: {}", preData.getAcntNum());
                pay01SectorDataTasklet.generateAndSave(preData, sector, details);
                break;

            case "INV01":
                log.debug("INV01 섹터 처리 호출 - acntNum: {}", preData.getAcntNum());
                inv01SectorDataTasklet.generateAndSave(preData, sector, details);
                break;

            case "PSC01":
                log.debug("PSC01 섹터 처리 호출 - acntNum: {}", preData.getAcntNum());
                psc01SectorDataTasklet.generateAndSave(preData, sector, details);
                break;

            default:
                log.warn("알 수 없는 섹터 코드 - sectorCd: {}, acntNum: {}", sectorCd, preData.getAcntNum());
                break;
        }
    }

    /**
     * 청구서 생성용 섹터 조회 (출력 조건 평가 포함)
     * POST /api/v1/bill-sectors/for-generation
     *
     * @param billOperCyclCd 청구서작업구분코드
     * @param preData 평가할 PreData 객체
     * @return 조건을 만족하는 섹터와 섹터 상세 목록
     */
    private List<Map<String, Object>> getSectorsForGeneration(
            String billOperCyclCd,
            PreData preData
    ) {
        String url = billManagementApiUrl + "/api/v1/bill-sectors/for-generation";

        log.debug("청구서 생성용 섹터 조회 API 호출 - URL: {}, billOperCyclCd: {}",
            url, billOperCyclCd);

        try {
            // 요청 body 생성
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("billOperCyclCd", billOperCyclCd);
            requestBody.put("preData", preData);

            // API 호출
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new org.springframework.http.HttpEntity<>(requestBody),
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.debug("청구서 생성용 섹터 조회 성공 - 섹터 개수: {}", response.getBody().size());
                return response.getBody();
            }

            log.warn("청구서 생성용 섹터 조회 실패 - status: {}", response.getStatusCode());
            return List.of();

        } catch (Exception e) {
            log.error("청구서 생성용 섹터 조회 API 호출 실패 - billOperCyclCd: {}",
                billOperCyclCd, e);
            return List.of();
        }
    }
}
