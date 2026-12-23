package kdjsystem.mllink.api;

import kdjsystem.mllink.dto.b2bmall.FamilyResultDto;
import kdjsystem.mllink.service.FamilyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 옵션 묶음 패밀리 수신 (2026-11-23, docs/color-variant-group 11번 설계 §3.4).
 *
 * POST /api/v1/b2bmall/find_family_keyset
 * {
 *   "V_USERID": "test1",                         로그용
 *   "V_DOMES": ["shop0319", "shop0120"],         셀러가 연결한 도매몰 shopcd(또는 DMM, OWN …)
 *   "V_DOME": "DMM",                             패밀리 도매몰(기본 DMM)
 *   "V_PAGE": 1, "V_PAGE_SIZE": 100,             최대 500
 *   "V_KEYWORD": "",                             패밀리 이름 검색
 *   "V_FAMILY_CODES": ["FAM000012584"]           단건 재조회(있으면 다른 필터 무시)
 * }
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/b2bmall/")
public class FamilyController {

    private final FamilyService familyService;

    @PostMapping("find_family_keyset")
    public FamilyResultDto findFamilyKeyset(@RequestBody Map<String, Object> parameters) {
        return familyService.find(parameters);
    }

    @PostMapping("search_family_keyset")
    public FamilyResultDto searchFamilyKeyset(@RequestBody Map<String, Object> parameters) {
        return familyService.search(parameters);
    }

    @PostMapping("find_family_by_option_codes")
    public Map<String, Object> findFamilyByOptionCodes(@RequestBody Map<String, Object> parameters) {
        return familyService.findByOptionCodes(parameters);
    }

}
