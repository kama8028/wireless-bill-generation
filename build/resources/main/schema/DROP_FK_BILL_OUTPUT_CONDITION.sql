-- ========================================
-- BILL_OUTPUT_CONDITION FK 제약조건 삭제
-- ========================================

-- FK 제약조건 삭제
ALTER TABLE BILLING.BILL_OUTPUT_CONDITION
DROP CONSTRAINT FK_BILL_OUTPUT_CONDITION_RULE;

COMMIT;

-- 제약조건 확인
SELECT constraint_name, constraint_type, table_name
FROM user_constraints
WHERE table_name = 'BILL_OUTPUT_CONDITION';
