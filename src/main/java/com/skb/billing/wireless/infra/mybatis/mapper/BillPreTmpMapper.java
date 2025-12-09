package com.skb.billing.wireless.infra.mybatis.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * ZINV_BILL_PRE_TMP 테이블 Mapper
 */
@Mapper
public interface BillPreTmpMapper {

    /**
     * ZINV_BILL_PRE_TMP 전체 조회
     * @return Map 리스트
     */
    List<Map<String, Object>> selectAll();
}
