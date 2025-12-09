package com.skb.billing.wireless.infra.mybatis.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * ZINV_SVC_INV_SPC 테이블 Mapper
 */
@Mapper
public interface InvoiceDataMapper {

    /**
     * ZINV_SVC_INV_SPC 전체 조회
     * @return 청구 데이터 Map 리스트
     */
    List<Map<String, Object>> selectAll();
}
