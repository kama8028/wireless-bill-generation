package com.skb.billing.wireless.domain.model;

import lombok.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 무선청구서 사전 데이터 (메모리상 구조체)
 * Step 1, 2에서 데이터를 읽어 메모리에 저장
 */
@Getter
@Builder(toBuilder = true)
@EqualsAndHashCode(of = {"billOperCyclCd", "acntNum", "billOperNum"})
@ToString
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PreData {

    // ========== 복합키 필드 ==========
    private String billOperCyclCd;  // 청구서작업구분코드
    private String acntNum;         // 계정번호
    private String billOperNum;     // 청구서작업번호

    // ========== 속성 데이터 (Map 형태) ==========
    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();

    /**
     * 속성 값 추가
     */
    public void putAttribute(String key, Object value) {
        this.attributes.put(key, value);
    }

    /**
     * 속성 값 조회
     */
    public Object getAttribute(String key) {
        return this.attributes.get(key);
    }

    /**
     * 속성 값 조회 (타입 지정)
     */
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key, Class<T> type) {
        return (T) this.attributes.get(key);
    }

    /**
     * 여러 속성 한번에 추가
     */
    public void putAllAttributes(Map<String, Object> newAttributes) {
        this.attributes.putAll(newAttributes);
    }

    /**
     * Step 2에서 청구 데이터 병합
     */
    public PreData mergeInvoiceData(Map<String, Object> invoiceData) {
        Map<String, Object> mergedAttributes = new HashMap<>(this.attributes);
        mergedAttributes.putAll(invoiceData);

        return this.toBuilder()
            .attributes(mergedAttributes)
            .build();
    }

    /**
     * 복합키 생성
     */
    public String getCompositeKey() {
        return billOperCyclCd + "|" + acntNum + "|" + billOperNum;
    }
}
