-- ========================================
-- BILLING123 사용자 생성 및 권한 부여
-- ========================================
-- 실행 방법: sqlplus sys/패스워드@localhost:1521/FREEPDB1 as sysdba

-- 기존 사용자가 있다면 삭제 (선택사항)
-- DROP USER billing123 CASCADE;

-- 새 사용자 생성
CREATE USER billing123 IDENTIFIED BY billing123;

-- 기본 연결 권한
GRANT CONNECT TO billing123;
GRANT RESOURCE TO billing123;
GRANT CREATE SESSION TO billing123;

-- 객체 생성 권한
GRANT CREATE TABLE TO billing123;
GRANT CREATE VIEW TO billing123;
GRANT CREATE SEQUENCE TO billing123;
GRANT CREATE PROCEDURE TO billing123;

-- 테이블스페이스 사용 권한
GRANT UNLIMITED TABLESPACE TO billing123;

-- Spring Batch 메타 테이블을 위한 권한
GRANT CREATE ANY TABLE TO billing123;
GRANT ALTER ANY TABLE TO billing123;

-- 사용자 생성 확인
SELECT username, account_status, default_tablespace
FROM dba_users
WHERE username = 'BILLING123';

-- ========================================
-- BILLING 스키마의 테이블 접근 권한 부여
-- (BILLING 스키마의 테이블을 사용할 경우)
-- ========================================
-- BILLING 사용자로 실행:
-- GRANT SELECT, INSERT, UPDATE, DELETE ON BILLING.ZINV_BILL_PRE_TMP TO billing123;
-- GRANT SELECT, INSERT, UPDATE, DELETE ON BILLING.ZINV_SVC_INV_SPC TO billing123;

COMMIT;
