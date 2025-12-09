package com.skb.billing.wireless.common.context;

import com.skb.billing.wireless.domain.model.PreData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PreData를 메모리에 보관하는 Singleton 컨텍스트
 * Thread-Safe
 */
@Slf4j
@Component
public class PreDataContextHolder {

    private static final Map<String, PreData> preDataMap = new ConcurrentHashMap<>();

    /**
     * PreData 저장
     */
    public void put(PreData preData) {
        String key = preData.getCompositeKey();
        preDataMap.put(key, preData);
        log.debug("PreData 저장: {}", key);
    }

    /**
     * PreData 조회
     */
    public PreData get(String billOperCyclCd, String acntNum, String billOperNum) {
        String key = billOperCyclCd + "|" + acntNum + "|" + billOperNum;
        return preDataMap.get(key);
    }

    /**
     * PreData 업데이트
     */
    public void update(PreData preData) {
        String key = preData.getCompositeKey();
        preDataMap.put(key, preData);
        log.debug("PreData 업데이트: {}", key);
    }

    /**
     * 전체 초기화 (Job 시작 전)
     */
    public void clear() {
        preDataMap.clear();
        log.info("PreDataContextHolder 초기화 완료");
    }

    /**
     * 전체 데이터 조회
     */
    public Collection<PreData> getAll() {
        return preDataMap.values();
    }

    /**
     * 현재 저장된 데이터 개수
     */
    public int size() {
        return preDataMap.size();
    }
}
