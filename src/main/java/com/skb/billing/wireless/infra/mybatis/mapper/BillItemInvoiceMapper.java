package com.skb.billing.wireless.infra.mybatis.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 청구서 항목별 금액 조회 Mapper
 */
@Mapper
public interface BillItemInvoiceMapper {

    /**
     * 세금 포함 청구 항목 조회
     *
     * @param invDt 청구년월
     * @param acntNum 계정번호
     * @return 청구 항목 리스트
     */
    List<Map<String, Object>> selectBillItemsWithTax(
            @Param("invDt") String invDt,
            @Param("acntNum") String acntNum
    );

    /**
     * 세금 제외 청구 항목 조회
     *
     * @param invDt 청구년월
     * @param acntNum 계정번호
     * @return 청구 항목 리스트
     */
    List<Map<String, Object>> selectBillItemsWithoutTax(
            @Param("invDt") String invDt,
            @Param("acntNum") String acntNum
    );
}
