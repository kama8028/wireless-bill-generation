package com.skb.billing.wireless.infra.mybatis.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 소액결제 내역 조회 Mapper
 */
@Mapper
public interface MicropayDetailMapper {

    /**
     * 소액결제 내역 조회
     *
     * @param invDt 청구년월
     * @param acntNum 계정번호
     * @return 소액결제 내역 리스트
     */
    List<Map<String, Object>> selectMicropayDetails(
            @Param("invDt") String invDt,
            @Param("acntNum") String acntNum
    );

    /**
     * 소액결제 건수 조회
     *
     * @param invDt 청구년월
     * @param acntNum 계정번호
     * @return 소액결제 건수
     */
    int countMicropayDetails(
            @Param("invDt") String invDt,
            @Param("acntNum") String acntNum
    );
}
