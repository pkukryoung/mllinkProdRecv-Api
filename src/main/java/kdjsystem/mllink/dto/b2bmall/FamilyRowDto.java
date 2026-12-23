package kdjsystem.mllink.dto.b2bmall;

import lombok.Data;

/**
 * pg 함수 mlinkdw.fn_family_keyset 한 행 (옵션 묶음 패밀리, 2026-11-23).
 * 컬럼 이름 그대로 받는다(MyBatis 이름 매핑).
 */
@Data
public class FamilyRowDto {
    private String family_code;     // FAM + 9자리 고정 코드
    private String iname;           // 묶음 기본 이름
    private String dome_code;       // 패밀리 도매몰(DMM 등)
    private String partner_id;      // 대표 업체(묶음 주인이 계획에 있으면 묶음 주인)
    private String rep_icode;       // 대표 상품 코드(상세·이미지를 가져올 원본 상품)
    private String image;           // 대표 이미지
    private String family_axis;     // COLOR / SIZE / ETC
    private String family_plan;     // SINGLE / SPLIT2
    private Integer price;          // 옵션 중 가장 낮은 도매가(기준가)
    private Integer plan_sum;       // 계획 상품합
    private Integer min_sum;        // 옵션마다 가장 싼 값의 합
    private Integer single_total;   // 한 곳 구매 총액(배송비 포함)
    private Integer plan_total;     // 계획 총액(배송비 포함)
    private Integer n_options;      // 옵션 수
    private String select_option;   // 도매 원본과 같은 형식 "[색상]\n블랙==8900=0=0=0\n…"
    private Integer search_total_count; // 필터 조회 전용
    private String option_sources;  // jsonb 문자열: 옵션별 원 도매 코드·업체·가격·추가금
}
