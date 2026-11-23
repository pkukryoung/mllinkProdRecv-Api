package kdjsystem.mllink.dto.b2bmall;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 코드 지정 재조회 한 행 (2026-11-23 점검 2차).
 * 요청 코드 1개 = 1행. 패밀리 상태·적격·공급 끊긴 옵션과 계획 결과(FamilyRowDto 칸, 계획 불가면 null)를
 * 한 SQL 문(같은 시점)에서 함께 받는다.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FamilyCodeRowDto extends FamilyRowDto {
    private String req_code;        // 요청한 코드
    private String fam_status;      // 그 도매몰(V_DOME)의 패밀리 상태(ACTIVE/RETIRED), 다른 도매몰이거나 없으면 null
    private Boolean fam_eligible;
    private String fam_reasons;     // 적격 제외 사유(쉼표)
    private String missing_opts;    // 셀러 도매몰 범위에 주문 가능한 공급이 없는 ACTIVE 옵션 순번(쉼표)
    private String cover_sources;   // jsonb 문자열: 공급이 있는 ACTIVE 옵션마다 지금 가장 싼 출처 1개
}
