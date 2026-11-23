package kdjsystem.mllink.dto.b2bmall;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * find_family_keyset 응답 (2026-11-23).
 * total_count·total_page 는 "적격 패밀리" 기준이다. 셀러 도매몰 범위로 계획을 다시 짜면 일부는 빠지므로
 * 한 페이지의 items 수가 page_size 보다 적을 수 있다 → 끝 판단은 has_next 로 한다.
 */
@Data
@Builder
public class FamilyResultDto {
    public String code;             // 0 정상, 그 밖은 오류
    public String message;
    public String current_page;
    public String page_size;
    public String total_count;
    public String total_page;
    public boolean has_next;
    public String domes;            // 실제로 쓴 도매몰 코드(DMM,OWN …)
    public int skipped_no_detail;   // 대표 상품 상세를 못 찾아 뺀 수
    public List<FamilyItemDto> items;
    /**
     * V_FAMILY_CODES 재조회일 때만: 요청한 코드마다 결과. RCP는 이 값으로 품절·은퇴를 판단한다(빈 결과만 보고 판단 금지).
     * result = SENT(items에 있음) / RETIRED(패밀리 은퇴 → 몰 품절) / NOT_ELIGIBLE(적격 아님, reasons에 사유)
     *        / PARTIAL_SUPPLY(missing_opts 옵션만 셀러 도매몰 범위에 공급 없음 → 그 옵션만 품절,
     *          나머지 옵션은 cover_sources[] 의 지금 출처로 바꿔 발주 — 해지된 도매몰 계정의 옛 출처로 발주하지 않게)
     *        / PENDING(적격 기록 없음 → 판단 보류, 품절하지 않음)
     *        / NO_PLAN(공급은 있으나 두 곳 이내 계획·가격·옵션가 규칙에 걸림 → 몰 품절)
     *        / NO_DETAIL(대표 상품 상세 조회 실패·변환 실패 → 일시 오류, 품절 처리하지 말고 다음에 다시)
     *        / NOT_FOUND(없는 코드이거나 다른 도매몰 소속 → 품절하지 않고 로그)
     * 판정은 한 SQL 문(같은 시점)에서 한다.
     */
    public List<Map<String, Object>> results;
}
