package com.skb.billing.wireless.infra.mybatis.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * ZINV_TMTH_BILL 테이블 Mapper
 * 섹터별 청구서 데이터 저장
 */
@Mapper
public interface BillDataMapper {

    /**
     * 청구서 섹터 데이터 INSERT
     *
     * @param acntNum 청구번호
     * @param sectClCd 섹터구분코드
     * @param serNum 일련번호
     * @param billOperNum 청구서작업번호
     * @param billData 청구데이터 (JSON 문자열)
     * @return 삽입된 행 수
     */
    int insertBillData(
            @Param("acntNum") String acntNum,
            @Param("sectClCd") String sectClCd,
            @Param("serNum") Integer serNum,
            @Param("billOperNum") String billOperNum,
            @Param("billData") String billData
    );

    /**
     * 청구번호와 섹터코드로 데이터 존재 여부 확인
     *
     * @param acntNum 청구번호
     * @param sectClCd 섹터구분코드
     * @return 존재 여부 (0 또는 1)
     */
    int existsBillData(
            @Param("acntNum") String acntNum,
            @Param("sectClCd") String sectClCd
    );

    /**
     * 청구번호와 섹터코드로 데이터 삭제
     *
     * @param acntNum 청구번호
     * @param sectClCd 섹터구분코드
     * @return 삭제된 행 수
     */
    int deleteBillData(
            @Param("acntNum") String acntNum,
            @Param("sectClCd") String sectClCd
    );
}
