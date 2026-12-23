package kdjsystem.mllink.mapper;

import kdjsystem.mllink.dto.b2bmall.FamilyRowDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 옵션 묶음 패밀리 수신 (2026-11-23, docs/color-variant-group 11번 설계 §3.4).
 * 계산은 pg 함수 mlinkdw.fn_family_keyset 에 있다(배치 서버 220 /opt/variant_family 배치가 표를 채움).
 * 배열 인자는 "{DMM,OWN}" 형식 문자열로 받아 text[] 로 바꾼다.
 */
@Mapper
public interface FamilyMapper {

    @Select("select family_code, iname, dome_code, partner_id, rep_icode, image, family_axis, family_plan, price, plan_sum, "
            + "min_sum, single_total, plan_total, n_options, select_option, option_sources::text as option_sources "
            + "from mlinkdw.fn_family_keyset(cast(#{V_DOMES_ARR} as text[]), #{V_DOME}, cast(#{V_FAMILY_CODES_ARR, jdbcType=VARCHAR} as text[]), "
            + "#{V_KEYWORD}, #{V_PAGE}, #{V_PAGE_SIZE})")
    List<FamilyRowDto> findFamilyKeyset(Map<String, Object> parameters);

    /**
     * 페이지 수 계산용: fn_family_keyset 의 fam CTE(페이지를 자르는 기준: 도매몰·적격·ACTIVE·키워드)와 같은 조건의 수.
     * 셀러 도매몰 범위는 페이지를 자른 뒤에 적용되므로 여기서 세지 않는다(FamilyService 주석 참고).
     * 키워드는 서비스에서 % _ \ 를 이스케이프해 넘긴다(LIKE 기본 이스케이프 문자 = \, 함수와 같음).
     */
    @Select("select count(*) from mlinkdw.variant_family f "
            + "join mlinkdw.variant_family_eligibility e on e.family_code = f.family_code and e.eligible "
            + "where f.status = 'ACTIVE' and f.dome_code = #{V_DOME} "
            + "and (#{V_KEYWORD} = '' or f.base_name ilike '%' || #{V_KEYWORD} || '%')")
    Integer countFamilies(Map<String, Object> parameters);

    // 먼저 적격 FAM의 첫 활성 구성원을 모아 대표 상품코드 순서로 조회한다.
    // 큰 원상품 표를 FAM 순서대로 수만 번 랜덤 조회하지 않도록 물리적인 접근 순서를 고정한다.
    @Select("<script>"
            + "WITH terms(term) AS (VALUES <foreach collection='terms' item='term' separator=','>(CAST(#{term} AS text))</foreach>), "
            + " <if test='searchType == &quot;CATEGORY&quot;'>"
            + " first_member AS MATERIALIZED ("
            + "   SELECT DISTINCT ON (m.family_code) m.family_code, m.rep_icode "
            + "   FROM mlinkdw.variant_family_member m "
            + "   JOIN mlinkdw.variant_family f ON f.family_code=m.family_code "
            + "   JOIN mlinkdw.variant_family_eligibility e ON e.family_code=f.family_code AND e.eligible "
            + "   WHERE m.status='ACTIVE' AND f.status='ACTIVE' AND f.dome_code=#{V_DOME} "
            + "   ORDER BY m.family_code,m.opt_no), "
            + " sorted_rep AS MATERIALIZED (SELECT DISTINCT rep_icode FROM first_member ORDER BY rep_icode), "
            + " category_matches AS MATERIALIZED ("
            + "   SELECT r.rep_icode FROM sorted_rep r CROSS JOIN LATERAL ("
            + "     SELECT d.cid,d.cate_fullname FROM mlinkdw.shopprodinfo_domeggook d "
            + "     WHERE d.icode=r.rep_icode LIMIT 1) d "
            + "   WHERE EXISTS (SELECT 1 FROM terms t WHERE d.cid=t.term OR d.cate_fullname ILIKE '%' || t.term || '%')), "
            + " </if>"
            + "matches AS ( "
            + " <choose>"
            + " <when test='searchType == &quot;CATEGORY&quot;'>"
            + " SELECT m.family_code FROM first_member m JOIN category_matches c USING (rep_icode) "
            + " </when>"
            + " <otherwise>"
            + " SELECT f.family_code FROM mlinkdw.variant_family f "
            + " JOIN mlinkdw.variant_family_eligibility e ON e.family_code = f.family_code AND e.eligible "
            + " WHERE f.status = 'ACTIVE' AND f.dome_code = #{V_DOME} "
            + " <choose>"
            + " <when test='searchType == &quot;NAME&quot;'>"
            + " AND EXISTS (SELECT 1 FROM terms t WHERE f.base_name ILIKE '%' || t.term || '%') "
            + " </when>"
            + " <when test='searchType == &quot;FAMILY_CODE&quot;'> AND f.family_code IN (SELECT term FROM terms) </when>"
            + " <when test='searchType == &quot;PRODUCT_CODE&quot;'>"
            + " AND f.family_code IN ("
            + "   SELECT m.family_code FROM mlinkdw.variant_family_member m "
            + "   WHERE m.status = 'ACTIVE' AND m.icodes &amp;&amp; ARRAY(SELECT CASE "
            + "     WHEN left(t.term, 3) = 'DMM' THEN substr(t.term, 4) ELSE t.term END FROM terms t) "
            + "   UNION "
            + "   SELECT m.family_code FROM terms t JOIN mlinkdw.variant_family_member m "
            + "     ON m.family_code = split_part(t.term, '-', 1) AND m.status = 'ACTIVE' "
            + "    AND t.term = m.family_code || '-' || CASE WHEN m.opt_no &lt; 10 THEN '0' ELSE '' END || m.opt_no::text "
            + "   UNION "
            + "   SELECT s.family_code FROM mlinkdw.variant_family_supply s "
            + "   JOIN mlinkdw.variant_family_member m ON m.family_code = s.family_code "
            + "        AND m.opt_no = s.opt_no AND m.status = 'ACTIVE' "
            + "   WHERE s.icode IN (SELECT term FROM terms) OR "
            + "     (CASE s.dome_code WHEN '3MR' THEN '3MRO' WHEN 'OWN' THEN '' WHEN 'ATZ' THEN '' WHEN 'CHG' THEN '' "
            + "       WHEN 'Hub' THEN '' WHEN 'SIN' THEN '' WHEN 'TOB' THEN '' ELSE s.dome_code END) || s.icode IN (SELECT term FROM terms) "
            + ") "
            + " </when>"
            + " <otherwise> AND false </otherwise>"
            + " </choose>"
            + " </otherwise>"
            + " </choose>"
            + "), page_codes AS ("
            + " SELECT array_agg(page.family_code::text) AS codes FROM (SELECT family_code FROM matches "
            + "   ORDER BY family_code OFFSET #{offset} LIMIT #{V_PAGE_SIZE}) page HAVING count(*) &gt; 0 "
            + "), planned AS ("
            + " SELECT k.* FROM page_codes p CROSS JOIN LATERAL mlinkdw.fn_family_keyset("
            + "   cast(#{V_DOMES_ARR} as text[]), #{V_DOME}, p.codes, '', 1, #{V_PAGE_SIZE}) k"
            + ") "
            + "SELECT total.search_total_count, k.family_code, k.iname, k.dome_code, k.partner_id, k.rep_icode, "
            + " k.image, k.family_axis, k.family_plan, k.price, k.plan_sum, k.min_sum, k.single_total, k.plan_total, "
            + " k.n_options, k.select_option, k.option_sources::text AS option_sources "
            + "FROM (SELECT count(*)::int AS search_total_count FROM matches) total "
            + "LEFT JOIN planned k ON true ORDER BY k.family_code "
            + "</script>")
    List<FamilyRowDto> searchFamilies(Map<String, Object> parameters);

    /**
     * 코드 지정 재조회(2026-11-23 점검 2차): 요청 코드마다 1행. 상태·적격·공급 끊긴 옵션과 계획 결과를
     * <b>한 SQL 문</b>으로 읽어 같은 시점에서 판정한다(배치가 중간에 갱신돼도 두 조회가 엇갈리지 않음).
     * 상태는 같은 도매몰(V_DOME)로만 찾는다 → 다른 도매몰 코드는 NOT_FOUND(계획 불가로 오판해 품절시키지 않음).
     */
    @Select("select c.code as req_code, f.status as fam_status, e.eligible as fam_eligible, "   // 적격 행이 없으면 null(확인 대기)
            + "coalesce(array_to_string(e.reasons, ','), '') as fam_reasons, "
            // 부분 계획(kp, 2026-11-23 점검 4차): 공급이 남은 옵션만으로 정규 계획과 같은 후보 필터(가격 이상치·상한)·10%·
            // 최대 두 곳 규칙을 적용한 결과. 판매 유지 옵션 출처 = kp 배정, 끊긴 옵션 = ACTIVE 옵션 중 kp 배정에 없는 것.
            + "case when kp.family_code is null then null else "
            + " (select string_agg(m.opt_no::text, ',' order by m.opt_no) from mlinkdw.variant_family_member m "
            + "  where m.family_code = f.family_code and m.status = 'ACTIVE' and not exists ("
            + "    select 1 from jsonb_array_elements(kp.option_sources) x where (x->>'opt_no')::int = m.opt_no)) end as missing_opts, "
            + "kp.option_sources::text as cover_sources, "
            + "k.family_code, k.iname, k.dome_code, k.partner_id, k.rep_icode, k.image, k.family_axis, k.family_plan, k.price, "
            + "k.plan_sum, k.min_sum, k.single_total, k.plan_total, k.n_options, k.select_option, k.option_sources::text as option_sources "
            + "from unnest(cast(#{V_FAMILY_CODES_ARR, jdbcType=VARCHAR} as text[])) with ordinality c(code, ord) "
            + "left join mlinkdw.variant_family f on f.family_code = c.code and f.dome_code = #{V_DOME} "
            + "left join mlinkdw.variant_family_eligibility e on e.family_code = f.family_code "
            + "left join mlinkdw.fn_family_keyset(cast(#{V_DOMES_ARR} as text[]), #{V_DOME}, "
            + "  cast(#{V_FAMILY_CODES_ARR, jdbcType=VARCHAR} as text[]), '', 1, #{V_PAGE_SIZE}) k on k.family_code = c.code "
            + "left join mlinkdw.fn_family_keyset(cast(#{V_DOMES_ARR} as text[]), #{V_DOME}, "
            + "  cast(#{V_FAMILY_CODES_ARR, jdbcType=VARCHAR} as text[]), '', 1, #{V_PAGE_SIZE}, true) kp on kp.family_code = c.code "
            + "order by c.ord")
    List<kdjsystem.mllink.dto.b2bmall.FamilyCodeRowDto> findFamilyByCodes(Map<String, Object> parameters);

    @Select("WITH requested AS (SELECT unnest(CAST(#{codes} AS text[])) AS code), "
            + "matches AS ( "
            + "  SELECT r.code, m.family_code, m.opt_no "
            + "    FROM requested r JOIN mlinkdw.variant_family_member m "
            + "      ON split_part(r.code, '-', 1) = m.family_code "
            + "     AND r.code = m.family_code || '-' || CASE WHEN m.opt_no < 10 THEN '0' ELSE '' END || m.opt_no::text "
            + "   WHERE m.status = 'ACTIVE' "
            + "  UNION "
            + "  SELECT r.code, m.family_code, m.opt_no "
            + "    FROM requested r JOIN mlinkdw.variant_family_member m "
            + "      ON left(r.code, 3) = 'DMM' AND m.icodes @> ARRAY[substr(r.code, 4)] "
            + "    JOIN mlinkdw.variant_family f ON f.family_code = m.family_code AND f.dome_code = 'DMM' "
            + "   WHERE m.status = 'ACTIVE' "
            + "  UNION "
            + "  SELECT r.code, s.family_code, s.opt_no "
            + "    FROM requested r JOIN mlinkdw.variant_family_supply s "
            // icode 자체에 이미 몰 접두사가 들어있는 도매(오너클랜 W/알테쇼핑 AZ/창고미미 OH/허브셀러 HS/신상마켓 TS/도비즌 DS)는
            // dome_code를 또 붙이면 안 된다(예: OWN+W0024B0 = "OWNW0024B0" 오판). 2026-12-03 확인(mlinkdw.variant_family_supply
            // 실데이터 + CLAUDE.md "접두사 없음" 표): 이 6개 도매는 icode 그대로가 실제 판매자상품코드다.
            + "      ON r.code = (CASE s.dome_code "
            + "                    WHEN '3MR' THEN '3MRO' "
            + "                    WHEN 'OWN' THEN '' WHEN 'ATZ' THEN '' WHEN 'CHG' THEN '' "
            + "                    WHEN 'Hub' THEN '' WHEN 'SIN' THEN '' WHEN 'TOB' THEN '' "
            + "                    ELSE s.dome_code END) || s.icode "
            + "    JOIN mlinkdw.variant_family_member m ON m.family_code = s.family_code AND m.opt_no = s.opt_no "
            + "   WHERE m.status = 'ACTIVE' "
            + ") "
            + "SELECT m.family_code "
            + "  FROM matches m JOIN mlinkdw.variant_family f ON f.family_code = m.family_code "
            + " WHERE f.status = 'ACTIVE' "
            + " GROUP BY m.family_code "
            + "HAVING count(*) = #{count} AND count(DISTINCT m.code) = #{count} "
            + "   AND count(DISTINCT m.opt_no) = #{count} "
            + "   AND (SELECT count(*) FROM mlinkdw.variant_family_member a "
            + "         WHERE a.family_code = m.family_code AND a.status = 'ACTIVE') = #{count} "
            + " ORDER BY m.family_code LIMIT 2 ")
    List<String> findFamilyByOptionCodes(Map<String, Object> parameters);

}
