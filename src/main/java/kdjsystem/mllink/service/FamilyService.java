package kdjsystem.mllink.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kdjsystem.mllink.dto.b2bmall.FamilyCodeRowDto;
import kdjsystem.mllink.dto.b2bmall.FamilyItemDto;
import kdjsystem.mllink.dto.b2bmall.FamilyResultDto;
import kdjsystem.mllink.dto.b2bmall.FamilyRowDto;
import kdjsystem.mllink.dto.b2bmall.ProductItemDto;
import kdjsystem.mllink.mapper.B2BMallMapper;
import kdjsystem.mllink.mapper.FamilyMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 옵션 묶음 패밀리 수신 (2026-11-23, docs/color-variant-group 11번 설계 §3.4·§4.7).
 *
 * 1) 셀러가 연결한 도매몰(shopcd 또는 도매몰 코드) → pg 도매몰 코드(DMM, OWN …)
 * 2) mlinkdw.fn_family_keyset 으로 그 범위 안에서 다시 짠 발주 계획·옵션 출처를 받는다
 * 3) 대표 상품의 상세·이미지·카테고리는 기존 수신 함수(ywapi_products_list_keyset_supply)를 상품 코드 목록으로 불러
 *    기존 수신과 같은 값(카테고리 판정 반영 포함)을 쓴다
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FamilyService {

    private final FamilyMapper familyMapper;
    private final B2BMallMapper b2BMallMapper;
    private final ObjectMapper objectMapper;

    /** RCP 도매몰 shopcd(ShopCommon) → pg 도매몰 코드 */
    private static final Map<String, String> SHOPCD_TO_DOME = new HashMap<>();
    /** pg 도매몰 코드 → 원본 상품 표(수신 함수 V_DOME) */
    private static final Map<String, String> DOME_TABLE = new HashMap<>();

    static {
        SHOPCD_TO_DOME.put("shop0319", "DMM");   // 도매매
        SHOPCD_TO_DOME.put("shop0120", "OWN");   // 오너클랜
        SHOPCD_TO_DOME.put("shop0283", "SIN");   // 도매의신
        SHOPCD_TO_DOME.put("shop0284", "SIN");   // 도매의신2
        SHOPCD_TO_DOME.put("shop0203", "CHG");   // 도매창고
        SHOPCD_TO_DOME.put("shop9994", "3MR");   // 쓰리엠알오
        SHOPCD_TO_DOME.put("shop0316", "TOB");   // 투비즈온
        SHOPCD_TO_DOME.put("shop9995", "ZEN");   // 젠트레이드
        SHOPCD_TO_DOME.put("shop5001", "Hub");   // 허브셀러
        SHOPCD_TO_DOME.put("shop0204", "STY");   // 스타일도매
        SHOPCD_TO_DOME.put("shop9991", "ATZ");   // 도매아토즈
        SHOPCD_TO_DOME.put("shop0205", "SLH");   // 셀러해
        SHOPCD_TO_DOME.put("shop0206", "JHM");   // 장학문구사

        DOME_TABLE.put("DMM", "shopprodinfo_domeggook");
        DOME_TABLE.put("OWN", "shopprodinfo_ownerclan");
        DOME_TABLE.put("SIN", "shopprodinfo_domesin");
        DOME_TABLE.put("CHG", "shopprodinfo_domechanggo");
        DOME_TABLE.put("3MR", "shopprodinfo_threemro");
        DOME_TABLE.put("TOB", "shopprodinfo_tobizon");
        DOME_TABLE.put("ZEN", "shopprodinfo_zentrade");
        DOME_TABLE.put("Hub", "shopprodinfo_hubseller");
        DOME_TABLE.put("STY", "shopprodinfo_styledome");
        DOME_TABLE.put("ATZ", "shopprodinfo_domeatoz");
        DOME_TABLE.put("SLH", "shopprodinfo_sellerha");
        DOME_TABLE.put("JHM", "shopprodinfo_jhmungu");
    }

    private static final Pattern FAM_CODE = Pattern.compile("^FAM\\d{9}$");
    private static final Pattern SAFE_ICODE = Pattern.compile("^[A-Za-z0-9_\\-]{1,40}$");
    private static final int DEFAULT_PAGE_SIZE = 100;
    private static final int MAX_PAGE_SIZE = 500;
    private static final int MAX_KEYWORD = 50;

    public FamilyResultDto search(Map<String, Object> parameters) {
        String type = str(parameters.get("V_SEARCH_TYPE"));
        if (!Arrays.asList("NAME", "FAMILY_CODE", "CATEGORY", "PRODUCT_CODE").contains(type)) {
            return error("지원하지 않는 옵션묶음 검색 조건입니다.");
        }
        Set<String> terms = new LinkedHashSet<>();
        for (String input : toList(parameters.get("V_SEARCH_TERMS"))) {
            if (input.length() > MAX_KEYWORD) return error("검색어는 항목당 50자 이내로 입력해 주세요.");
            String term = input;
            if ("FAMILY_CODE".equals(type) || "PRODUCT_CODE".equals(type)) {
                term = term.toUpperCase(Locale.ROOT);
                if (!("FAMILY_CODE".equals(type) ? FAM_CODE : SAFE_ICODE).matcher(term).matches()) {
                    return error("검색할 코드 형식을 확인해 주세요.");
                }
            } else {
                term = escapeLike(term);
            }
            terms.add(term);
            if (terms.size() > 100) return error("검색어는 한 번에 100개까지 입력할 수 있습니다.");
        }
        if (terms.isEmpty()) return error("검색어를 입력해 주세요.");
        return find(parameters, type, new ArrayList<>(terms));
    }

    public FamilyResultDto find(Map<String, Object> p) {
        return find(p, null, Collections.emptyList());
    }

    private FamilyResultDto find(Map<String, Object> p, String searchType, List<String> terms) {
        try {
            // 도매몰 범위
            LinkedHashSet<String> domes = new LinkedHashSet<>();
            for (String v : toList(p.get("V_DOMES"))) {
                String d = SHOPCD_TO_DOME.containsKey(v) ? SHOPCD_TO_DOME.get(v) : (DOME_TABLE.containsKey(v) ? v : null);
                if (d != null) {
                    domes.add(d);
                }
            }
            if (domes.isEmpty()) {
                return error("V_DOMES 가 비었거나 알 수 없는 도매몰입니다");
            }
            String dome = str(p.get("V_DOME"));
            if (dome.isEmpty()) {
                dome = "DMM";
            }
            if (!DOME_TABLE.containsKey(dome)) {
                return error("알 수 없는 V_DOME: " + dome);
            }
            if (searchType != null && !"DMM".equals(dome)) {
                return error("옵션묶음 검색은 도매매 패밀리에 적용됩니다.");
            }
            // 코드 지정 재조회는 기존 수신·품절 확인 API에서만 적용한다.
            LinkedHashSet<String> codeSet = new LinkedHashSet<>();
            for (String c : searchType == null ? toList(p.get("V_FAMILY_CODES")) : Collections.<String>emptyList()) {
                if (!FAM_CODE.matcher(c).matches()) {
                    return error("잘못된 패밀리 코드: " + c);
                }
                codeSet.add(c);
            }
            if (codeSet.size() > MAX_PAGE_SIZE) {
                return error("V_FAMILY_CODES 는 한 번에 " + MAX_PAGE_SIZE + "개까지입니다");
            }
            List<String> codes = new ArrayList<>(codeSet);
            int page = Math.max(1, toInt(p.get("V_PAGE"), 1));
            int size = toInt(p.get("V_PAGE_SIZE"), DEFAULT_PAGE_SIZE);
            size = Math.max(1, Math.min(MAX_PAGE_SIZE, size));
            // 키워드: 길이 제한 + LIKE 와일드카드(% _ \) 이스케이프 → "%" 한 글자로 전체 읽기 막음
            String keyword = str(p.get("V_KEYWORD")).trim();
            if (keyword.length() > MAX_KEYWORD) {
                keyword = keyword.substring(0, MAX_KEYWORD);
            }
            keyword = escapeLike(keyword);
            if (!codes.isEmpty()) {   // 코드 지정이면 다른 필터 무시, 한 번에
                page = 1;
                size = codes.size();
                keyword = "";
            }

            Map<String, Object> in = new HashMap<>();
            in.put("V_DOMES_ARR", "{" + String.join(",", domes) + "}");
            in.put("V_DOME", dome);
            in.put("V_FAMILY_CODES_ARR", codes.isEmpty() ? null : "{" + String.join(",", codes) + "}");
            in.put("V_KEYWORD", keyword);
            in.put("V_PAGE", page);
            in.put("V_PAGE_SIZE", size);

            long t0 = System.currentTimeMillis();
            List<FamilyRowDto> rows;
            List<FamilyCodeRowDto> codeRows = null;
            int total;
            if (searchType != null) {
                in.put("searchType", searchType);
                in.put("terms", terms);
                in.put("offset", (long) (page - 1) * size);
                List<FamilyRowDto> searched = familyMapper.searchFamilies(in);
                total = searched.isEmpty() ? 0 : nz(searched.get(0).getSearch_total_count());
                rows = new ArrayList<>();
                for (FamilyRowDto row : searched) {
                    if (row.getFamily_code() != null) rows.add(row);
                }
            } else if (codes.isEmpty()) {
                rows = familyMapper.findFamilyKeyset(in);
                total = nz(familyMapper.countFamilies(in));
            } else {   // 코드 지정: 계획 결과와 상태를 한 SQL 문(같은 시점)으로
                codeRows = familyMapper.findFamilyByCodes(in);
                rows = new ArrayList<>();
                for (FamilyCodeRowDto r : codeRows) {
                    if (r.getFamily_code() != null) {
                        rows.add(r);
                    }
                }
                total = rows.size();
            }
            // 총건수 = 함수가 페이지를 나누는 기준(도매몰·적격·ACTIVE·키워드)과 같은 조건의 수.
            // 함수는 이 기준으로 page_size 개를 먼저 자른 뒤 셀러 범위로 계획을 짜서 일부를 빼므로, 한 페이지 결과가
            // page_size 보다 적거나 0개여도 다음 페이지는 있을 수 있다. 그래서 has_next 를 "결과 수 < page_size"로 판단하면
            // 중간에 멈춘다 → 총 페이지 수(유한) 기준으로 둔다. 빈 페이지가 끝없이 나오지는 않는다.
            long t1 = System.currentTimeMillis();

            Map<String, ProductItemDto> detail = loadDetails(dome, rows);
            List<FamilyItemDto> items = new ArrayList<>();
            Set<String> sent = new HashSet<>();
            Set<String> noDetail = new HashSet<>();
            int skipped = 0;
            for (FamilyRowDto r : rows) {
                ProductItemDto d = detail.get(r.getRep_icode());
                if (d == null) {   // 대표 상품이 원본 표에서 사라짐(또는 건강기능식품·의료용 전용 수신 대상) → 이번 응답에서 뺀다
                    skipped++;
                    noDetail.add(r.getFamily_code());
                    continue;
                }
                try {
                    items.add(toItem(r, d));
                    sent.add(r.getFamily_code());
                } catch (Exception e) {   // 한 행(option_sources 등)이 깨져도 페이지 전체를 버리지 않는다
                    log.warn("find_family_keyset 행 변환 실패 {}: {}", r.getFamily_code(), e.toString());
                    skipped++;
                    noDetail.add(r.getFamily_code());
                }
            }
            List<Map<String, Object>> results = codeRows == null ? null : codeResults(codeRows, sent, noDetail);
            log.info("find_family_keyset user={} domes={} page={} size={} rows={} items={} skipped={} fn={}ms detail={}ms",
                    str(p.get("V_USERID")), domes, page, size, rows.size(), items.size(), skipped, t1 - t0,
                    System.currentTimeMillis() - t1);

            int totalPage = (int) Math.ceil(total / (double) size);
            return FamilyResultDto.builder()
                    .code("0")
                    .message(items.isEmpty() ? "0" : "1")
                    .current_page(String.valueOf(page))
                    .page_size(String.valueOf(size))
                    .total_count(String.valueOf(total))
                    .total_page(String.valueOf(totalPage))
                    .has_next(codes.isEmpty() && page < totalPage)
                    .domes(String.join(",", domes))
                    .skipped_no_detail(skipped)
                    .items(items)
                    .results(results)
                    .build();
        } catch (Exception ex) {
            log.error("find_family_keyset 오류", ex);
            return error("옵션 묶음 조회 중 서버 오류가 났습니다");   // DB 오류 문구는 로그에만 남긴다
        }
    }

    /**
     * 코드 지정 재조회의 코드별 결과. 빈 결과를 곧바로 품절로 보면 일시 오류(NO_DETAIL)까지 품절이 되므로
     * 은퇴·적격 아님·계획 불가·상세 실패·없는 코드를 나눠 돌려준다(2026-11-23 점검).
     */
    private List<Map<String, Object>> codeResults(List<FamilyCodeRowDto> codeRows, Set<String> sent, Set<String> noDetail) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (FamilyCodeRowDto s : codeRows) {
            String c = s.getReq_code();
            String reasons = "";
            String missing = s.getMissing_opts() == null ? "" : s.getMissing_opts();
            String result;
            if (sent.contains(c)) {
                result = "SENT";
                missing = "";
            } else if (noDetail.contains(c)) {
                result = "NO_DETAIL";
            } else if (s.getFam_status() == null) {
                result = "NOT_FOUND";        // 없는 코드이거나 다른 도매몰(V_DOME) 소속
            } else if (!"ACTIVE".equals(s.getFam_status())) {
                result = "RETIRED";
            } else if (s.getFam_eligible() == null) {
                result = "PENDING";          // 적격 기록 없음(배치 중간 등) → 판단 보류, 품절하지 않음(2026-11-23 점검 3차)
                reasons = "ELIGIBILITY_MISSING";
            } else if (!s.getFam_eligible()) {
                result = "NOT_ELIGIBLE";
                reasons = s.getFam_reasons();
            } else if (!missing.isEmpty()) {
                result = "PARTIAL_SUPPLY";   // 일부 옵션의 공급이 셀러 도매몰 범위에서 끊김 → missing_opts 옵션만 품절 대상
            } else {
                result = "NO_PLAN";          // 공급은 있으나 두 곳 이내 계획·가격·옵션가 규칙에 걸림
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("family_code", c);
            m.put("result", result);
            m.put("reasons", reasons);
            m.put("missing_opts", missing);
            if ("PARTIAL_SUPPLY".equals(result)) {
                // 판매를 이어 갈 옵션의 지금 출처(셀러 도매몰 범위 안 가장 싼 주문 가능 상품). RCP는 저장된 출처 대신 이것으로 바꾼다.
                try {
                    m.put("cover_sources", s.getCover_sources() == null ? null : objectMapper.readTree(s.getCover_sources()));
                } catch (Exception e) {
                    log.warn("cover_sources 변환 실패 {}: {}", c, e.toString());
                    m.put("result", "NO_DETAIL");   // 출처를 못 주면 품절 판단도 보류
                }
            }
            out.add(m);
        }
        return out;
    }

    /** 대표 상품 상세: 기존 수신 함수를 상품 코드 목록(V_ICODE_TYPE=0)으로 부른다 */
    private Map<String, ProductItemDto> loadDetails(String dome, List<FamilyRowDto> rows) {
        LinkedHashSet<String> icodes = new LinkedHashSet<>();
        for (FamilyRowDto r : rows) {
            String ic = r.getRep_icode();
            if (ic != null && SAFE_ICODE.matcher(ic).matches()) {   // 수신 함수가 동적 SQL 이라 글자 검사
                icodes.add(ic);
            }
        }
        Map<String, ProductItemDto> out = new HashMap<>();
        if (icodes.isEmpty()) {
            return out;
        }
        Map<String, Object> q = new HashMap<>();
        q.put("V_DOME", DOME_TABLE.get(dome));
        q.put("V_SDATE", "");                       // 등록일 조건 없음('' 이상 = 전부, 빈 등록일 포함)
        q.put("V_EDATE", "9999-12-31 23:59:59");
        for (String k : new String[]{"V_CID_TYPE", "V_ES_CODE", "V_IS_OVERSEAS", "V_LIST_OPTION_USE", "V_VENDER_M_CODE_TYPE",
                "V_VENDER_M_CODE", "V_Q", "V_IS_TAX", "V_IS_RETURN", "V_IS_LIMIT", "V_DELIVERY_TYPE", "V_ADULT", "V_STATUS",
                "V_VENDER_GRADE", "V_DELIVERY_AVG"}) {
            q.put(k, "");
        }
        for (String k : new String[]{"V_MIN_AMOUNT", "V_MAX_AMOUNT", "V_DELIVERY_AMOUNT_MIN", "V_DELIVERY_AMOUNT_MAX",
                "V_RDELIVERY_AMOUNT_MIN", "V_RDELIVERY_AMOUNT_MAX"}) {
            q.put(k, 0);
        }
        q.put("V_ICODE_TYPE", "0");
        q.put("V_ICODE_ARR", "'" + String.join("','", icodes) + "'");   // 함수가 앞뒤 한 글자씩 떼고 IN ('…') 로 만든다
        q.put("V_PAGE", 1);
        q.put("V_LAST_REG_DATETIME", null);
        q.put("V_LAST_ICODE", null);
        q.put("V_LIMIT", icodes.size() + 1);
        for (ProductItemDto d : b2BMallMapper.find_keyset(q)) {
            out.put(d.getIcode(), d);
        }
        return out;
    }

    private FamilyItemDto toItem(FamilyRowDto r, ProductItemDto d) throws Exception {
        FamilyItemDto it = new FamilyItemDto();
        BeanUtils.copyProperties(d, it);
        it.setIcode(r.getFamily_code());
        it.setIname(r.getIname());
        it.setPrice(r.getPrice());
        it.setVender_code(r.getPartner_id());
        it.setSelect_option(r.getSelect_option());
        // 판매상태는 패밀리 기준이다. 함수는 주문 가능한(판매중·자체 옵션 1개 이하) 공급 상품으로만 모든 옵션을 덮을 때
        // 패밀리를 돌려주므로 돌려받은 패밀리는 판매 가능하다. 대표 상품은 상세·이미지 출처일 뿐이고 계획에 없을 수도 있어
        // 대표 상품의 품절·단종을 패밀리 상태로 쓰면 안 된다.
        it.setStatus("0");
        // 소비자가는 패밀리 기준가보다 낮을 수 없다(대표 상품 값이 더 싸면 기준가로)
        if (it.getPrice_consumer() == null || it.getPrice_consumer() < r.getPrice()) {
            it.setPrice_consumer(r.getPrice());
        }
        it.setFamily_code(r.getFamily_code());
        it.setDome_code(r.getDome_code());
        it.setRep_icode(r.getRep_icode());
        it.setFamily_axis(r.getFamily_axis());
        it.setFamily_plan(r.getFamily_plan());
        it.setPlan_sum(r.getPlan_sum());
        it.setMin_sum(r.getMin_sum());
        it.setSingle_total(r.getSingle_total());
        it.setPlan_total(r.getPlan_total());
        it.setN_options(r.getN_options());
        JsonNode src = r.getOption_sources() == null ? null : objectMapper.readTree(r.getOption_sources());
        it.setOption_sources(src);
        return it;
    }

    private static String escapeLike(String term) {
        return term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static FamilyResultDto error(String msg) {
        return FamilyResultDto.builder().code("1").message(msg).items(new ArrayList<FamilyItemDto>()).build();
    }

    /** JSON 배열 / List / "a,b" 문자열 모두 받는다 */
    private static List<String> toList(Object v) {
        List<String> out = new ArrayList<>();
        if (v == null) {
            return out;
        }
        if (v instanceof Collection) {
            for (Object o : (Collection<?>) v) {
                if (o != null && !o.toString().trim().isEmpty()) {
                    out.add(o.toString().trim());
                }
            }
            return out;
        }
        for (String s : v.toString().replace("[", "").replace("]", "").replace("\"", "").split(",")) {
            if (!s.trim().isEmpty()) {
                out.add(s.trim());
            }
        }
        return out;
    }

    private static String str(Object v) {
        return v == null ? "" : v.toString();
    }

    private static int toInt(Object v, int def) {
        try {
            return Integer.parseInt(v.toString().trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }

    public Map<String, Object> findByOptionCodes(Map<String, Object> parameters) {
        List<String> codes = toList(parameters.get("V_OPTION_CODES"));
        Set<String> unique = new LinkedHashSet<>(codes);
        if (codes.size() < 2 || codes.size() > 200 || unique.size() != codes.size()
                || codes.stream().anyMatch(code -> !SAFE_ICODE.matcher(code).matches())) {
            return optionCodeLookupError("옵션상품코드를 2~200개 입력해 주세요. 중복 코드는 사용할 수 없습니다.");
        }
        Map<String, Object> in = new HashMap<>();
        in.put("codes", "{" + String.join(",", unique) + "}");
        in.put("count", unique.size());
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("code", "0");
            result.put("familyCodes", familyMapper.findFamilyByOptionCodes(in));
            return result;
        } catch (Exception error) {
            log.error("find_family_by_option_codes failed", error);
            return optionCodeLookupError("패밀리 상품코드 조회에 실패했습니다.");
        }
    }


    private static Map<String, Object> optionCodeLookupError(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", "1");
        result.put("message", message);
        return result;
    }
}
