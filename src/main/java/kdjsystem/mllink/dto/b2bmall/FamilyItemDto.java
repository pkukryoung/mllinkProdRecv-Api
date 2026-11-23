package kdjsystem.mllink.dto.b2bmall;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * find_family_keyset 응답 상품 1개 (2026-11-23, docs/color-variant-group 11번 설계 §3.4).
 * 기존 수신 상품 모양(ProductItemDto)에 패밀리 칸을 더한다 → RCP가 기존 수신 저장 경로를 그대로 쓴다.
 * icode = FAM 코드, iname·price·select_option·vender_code 는 패밀리 값, 나머지(상세·이미지·카테고리 등)는 대표 상품 값.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FamilyItemDto extends ProductItemDto {
    private String family_code;
    private String dome_code;
    private String rep_icode;
    private String family_axis;
    private String family_plan;
    private Integer plan_sum;
    private Integer min_sum;
    private Integer single_total;
    private Integer plan_total;
    private Integer n_options;
    private JsonNode option_sources;
}
