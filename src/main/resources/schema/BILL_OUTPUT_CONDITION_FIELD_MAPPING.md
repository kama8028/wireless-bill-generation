# BILL_OUTPUT_CONDITION 필드 매핑

## PreData 속성과 필드코드 매핑

### ZINV_BILL_PRE_TMP 기본 필드
| 필드코드 | 컬럼명 | 설명 | 타입 |
|---------|--------|------|------|
| BILL_OPER_CYCL_CD | billOperCyclCd | 청구운영주기코드 | STRING |
| ACNT_NUM | acntNum | 계정번호 | STRING |
| BILL_OPER_NUM | billOperNum | 청구서작업번호 | STRING |
| REP_SVC_MGMT_NUM | repSvcMgmtNum | 대표서비스관리번호 | STRING |
| REP_SVC_NUM | repSvcNum | 대표서비스번호 | STRING |
| CUST_NM | custNm | 고객명 | STRING |
| PRICE_PLAN_NAM | pricePlanNam | 요금제명 | STRING |
| BILL_STA_DT | billStaDt | 청구시작일자 | STRING |
| BILL_END_DT | billEndDt | 청구종료일자 | STRING |
| DOC_DT | docDt | 문서일자 | STRING |
| PAY_DUE_DT | payDueDt | 납부기한일자 | STRING |
| SVC_CNT | svcCnt | 서비스건수 | NUMBER |
| SVC_CD | svcCd | 서비스코드 | STRING |
| PAY_MTHD_CD | payMthdCd | 납부방법코드 | STRING |
| BILL_ISUE_TYP_CD | billIsueTypCd | 청구서발행유형코드 | STRING |
| UNDELIVERY_CNT | undeliveryCnt | 부달건수 | NUMBER |
| DPST_NM | dpstNm | 예금주명 | STRING |
| DPST_NUM | dpstNum | 예금주번호 | STRING |
| TAX_PRT_YN | taxPrtYn | 부가세출력여부 | STRING |

### ZINV_SVC_INV_SPC 청구 금액 필드
| 필드코드 | 컬럼명 | 설명 | 타입 |
|---------|--------|------|------|
| INV_DT | invDt | 청구일자 | STRING |
| INV_AMT | invAmt | 청구금액 | NUMBER |
| COL_BAMT | colBamt | 미납금액 | NUMBER |
| COM_BAMT_MONTHS | comBamtMonths | 미납개월수 | NUMBER |
| SURTAX_EXL_AMT | surtaxExlAmt | 부가세제외금액 | NUMBER |
| SPLY_PRC_AMT | splyPrcAmt | 공급가액 | NUMBER |
| SURTAX_AMT | surtaxAmt | 부가세액 | NUMBER |

## 코드값 참고 (확인 필요)

### BILL_ISUE_TYP_CD (청구서발행유형코드)
- `01`: 우편
- `02`: 이메일
- `03`: 문자
- `04`: 빌레터

### PAY_MTHD_CD (납부방법코드)
- `01`: 카드자동납부 ⭐ 자동납부
- `02`: 은행자동납부 ⭐ 자동납부
- `03`: 지로납부
- `04`: 입금전용계좌
- `05`: 간편결제자동납부 ⭐ 자동납부

**자동납부 대상**: '01', '02', '05'

## 규칙별 사용 필드 요약

### RULE 101
- COL_BAMT (미납금액)
- COM_BAMT_MONTHS (미납개월수)

### RULE 104
- BILL_ISUE_TYP_CD (청구서발행유형코드)
- BILL_OPER_NUM (청구서작업번호)
- UNDELIVERY_CNT (부달건수)

### RULE 105
- BILL_ISUE_TYP_CD (청구서발행유형코드)
- PAY_MTHD_CD (납부방법코드)
- INV_AMT (청구금액)
