# 무선청구서 생성 시스템 프로젝트 구조

```
wireless-bill-generation/
│
├── src/
│   └── main/
│      ├── java/
│      │   └── com/
│      │       └── skb/
│      │           └── billing/
│      │               └── wireless/
│      │                   ├── WirelessBillGenerationApplication.java
│      │                   │   └── 📌 메인 애플리케이션 (Spring Boot)
│      │                   │
│      │                   ├── batch/                          [배치 레이어]
│      │                   │   ├── config/
│      │                   │   │   ├── BatchDataSourceConfig.java
│      │                   │   │   │   └── 배치 데이터소스 설정
│      │                   │   │   ├── JobParameterConfig.java
│      │                   │   │   │   └── Job 파라미터 및 실행 설정
│      │                   │   │   └── RestClientConfig.java
│      │                   │   │       └── RestTemplate 설정
│      │                   │   │
│      │                   │   ├── job/
│      │                   │   │   └── WirelessBillGenerationJobConfig.java
│      │                   │   │       └── 📋 배치 Job 정의 (4단계)
│      │                   │   │
│      │                   │   ├── listener/
│      │                   │   │   └── PreDataJobListener.java
│      │                   │   │       └── Job 실행 전후 처리
│      │                   │   │
│      │                   │   └── tasklet/
│      │                   │       ├── BillPreTmpLoadTasklet.java
│      │                   │       │   └── ⚙️ Step 1: 사전 데이터 로드
│      │                   │       ├── InvoiceDataTasklet.java
│      │                   │       │   └── ⚙️ Step 2: 청구 데이터 병합
│      │                   │       ├── BillSendExclusionCheckTasklet.java
│      │                   │       │   └── ⚙️ Step 3: 발송 제외 대상 확인
│      │                   │       ├── BillSectorEvaluationTasklet.java
│      │                   │       │   └── ⚙️ Step 4: 섹터별 조건 평가
│      │                   │       │
│      │                   │       └── sector/                [섹터별 처리]
│      │                   │           ├── Com01SectorDataTasklet.java
│      │                   │           │   └── 공통정보 섹터 (COM01)
│      │                   │           ├── Pay01SectorDataTasklet.java
│      │                   │           │   └── 납부정보 섹터 (PAY01)
│      │                   │           ├── Inv01SectorDataTasklet.java
│      │                   │           │   └── 청구정보 섹터 (INV01)
│      │                   │           └── Psc01SectorDataTasklet.java
│      │                   │               └── 소액결제 섹터 (PSC01)
│      │                   │
│      │                   ├── common/                        [공통 레이어]
│      │                   │   └── context/
│      │                   │       └── PreDataContextHolder.java
│      │                   │           └── 💾 메모리 기반 데이터 저장소
│      │                   │
│      │                   ├── domain/                        [도메인 레이어]
│      │                   │   └── model/
│      │                   │       └── PreData.java
│      │                   │           └── 📦 청구서 사전 데이터 모델
│      │                   │
│      │                   └── infra/                         [인프라 레이어]
│      │                       └── mybatis/
│      │                           └── mapper/
│      │                               ├── BillDataMapper.java
│      │                               │   └── 청구서 데이터 매퍼 (ZINV_TMTH_BILL)
│      │                               ├── BillItemInvoiceMapper.java
│      │                               │   └── 청구서 항목 매퍼 (ZINV_BILL_ITM_INV_SPC)
│      │                               ├── BillPreTmpMapper.java
│      │                               │   └── 사전 임시 데이터 매퍼 (ZINV_BILL_PRE_TMP)
│      │                               ├── InvoiceDataMapper.java
│      │                               │   └── 청구 데이터 매퍼 (ZINV_SVC_INV_SPC)
│      │                               └── MicropayDetailMapper.java
│      │                                   └── 소액결제 매퍼 (ZINV_MICROPAY_DTL)
│      │
│      └── resources/
│          ├── application.yml
│          │   └── ⚙️ 애플리케이션 설정
│          │
│          ├── mybatis/
│          │   └── mapper/
│          │       ├── BillDataMapper.xml
│          │       ├── BillItemInvoiceMapper.xml
│          │       ├── BillPreTmpMapper.xml
│          │       ├── InvoiceDataMapper.xml
│          │       └── MicropayDetailMapper.xml
│          │
│          └── schema/                                [데이터베이스 스키마]
│              ├── ALL_TABLES_SETUP.sql
│              │   └── 📊 전체 테이블 생성 및 샘플 데이터
│              ├── CREATE_USER_BILLING123.sql
│              ├── DROP_FK_BILL_OUTPUT_CONDITION.sql
│              ├── RESET_BATCH_META.sql
│              ├── BILL_OUTPUT_CONDITION_FIELD_MAPPING.md
│              └── sequence-diagram.puml
│
├── build.gradle
│   └── 📦 Gradle 빌드 설정
│
├── settings.gradle
├── gradle.properties
├── gradlew.bat
├── run.bat
│   └── 🚀 배치 실행 스크립트
│
└── batch-run.log
    └── 📝 배치 실행 로그
```

## 📋 아키텍처 레이어

### 1️⃣ **Presentation Layer** (배치 실행)
- `WirelessBillGenerationApplication.java` - Spring Boot 메인
- `run.bat` - 배치 실행 스크립트

### 2️⃣ **Batch Layer** (배치 처리)
```
batch/
├── config/      → 설정 (DataSource, RestTemplate, JobParameter)
├── job/         → Job 정의 (4단계 Step 구성)
├── listener/    → Job 리스너 (전후 처리)
└── tasklet/     → Step 구현 (각 단계별 비즈니스 로직)
    └── sector/  → 섹터별 데이터 생성
```

### 3️⃣ **Domain Layer** (도메인 모델)
```
domain/
└── model/
    └── PreData.java  → 청구서 사전 데이터 (핵심 도메인)
```

### 4️⃣ **Infrastructure Layer** (데이터 접근)
```
infra/
└── mybatis/
    └── mapper/  → MyBatis 매퍼 인터페이스 및 XML
```

### 5️⃣ **Common Layer** (공통 유틸리티)
```
common/
└── context/
    └── PreDataContextHolder.java  → 메모리 기반 데이터 저장소
```

## 🔄 데이터 흐름

```
┌─────────────────────────────────────────────────────────────┐
│                    Spring Batch Job                         │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  Step 1: BillPreTmpLoadTasklet                              │
│  ├─ BillPreTmpMapper → ZINV_BILL_PRE_TMP                   │
│  └─ PreDataContextHolder (메모리 저장)                       │
│                                                               │
│  Step 2: InvoiceDataTasklet                                 │
│  ├─ InvoiceDataMapper → ZINV_SVC_INV_SPC                   │
│  └─ PreDataContextHolder (데이터 병합)                       │
│                                                               │
│  Step 3: BillSendExclusionCheckTasklet                      │
│  ├─ RestTemplate → Bill Management API                      │
│  └─ PreDataContextHolder (발송 제외 여부 설정)               │
│                                                               │
│  Step 4: BillSectorEvaluationTasklet                        │
│  ├─ RestTemplate → Bill Management API (섹터 조회)          │
│  ├─ Com01SectorDataTasklet ┐                                │
│  ├─ Pay01SectorDataTasklet ├─ BillDataMapper               │
│  ├─ Inv01SectorDataTasklet │  → ZINV_TMTH_BILL (저장)      │
│  └─ Psc01SectorDataTasklet ┘                                │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

## 🗄️ 데이터베이스 테이블

1. **BILL_OUTPUT_CONDITION** - 청구서 출력 조건 규칙
2. **ZINV_BILL_PRE_TMP** - 무선청구서 사전 임시 데이터
3. **ZINV_SVC_INV_SPC** - 서비스 청구 스펙 데이터
4. **ZINV_BILL_ITM_INV_SPC** - 청구서 항목별 금액
5. **ZINV_MICROPAY_DTL** - 소액결제 내역
6. **ZINV_TMTH_BILL** - 당월 청구서 (최종 출력)

## 🔧 주요 기술 스택

- **Spring Boot** - 애플리케이션 프레임워크
- **Spring Batch** - 배치 처리
- **MyBatis** - 데이터 접근
- **Oracle Database** - 데이터베이스
- **RestTemplate** - 외부 API 연동
- **Gradle** - 빌드 도구
