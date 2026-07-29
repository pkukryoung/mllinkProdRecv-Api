package kdjsystem.mllink.service;

import lombok.RequiredArgsConstructor;
import kdjsystem.mllink.dto.b2bmall.WinnerProdDto;
import kdjsystem.mllink.dto.b2bmall.WinnerResultDto;        
import kdjsystem.mllink.dto.b2bmall.CheckResultDto;
import kdjsystem.mllink.mapper.WinnerMapper;
import java.util.Map;
import java.util.List;  
import java.util.ArrayList;
import java.util.HashMap;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServletResponse;

import kdjsystem.mllink.web.HttpCacheControl;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class WinnerService {

    private final WinnerMapper winnerMapper;
    private final ObjectMapper objectMapper;

    // ex1) GET /api/v1/b2bmall/winner_info_get?items=[{"icode":"WFHMGTS","price":10000000,"dome_code":""}]
    // ex2) GET /api/v1/b2bmall/winner_info_get?P_ITEMS={"(WFHMGTS,10000000,)","(52649383,10000000,)"}
    public WinnerResultDto getWinnerInfoGet(Map<String, Object> parmaters, HttpServletResponse response) throws Exception{
        HttpCacheControl.setDefault(response);

        // GET에서는 items가 List로 들어오지 않음(쿼리스트링은 문자열).
        // - P_ITEMS: DB 함수 입력용 배열리터럴을 직접 전달(권장/가장 단순)
        // - items: JSON 문자열로 전달하면 서버에서 파싱 후 배열리터럴 생성
        String pItemsLiteral = isNullString(parmaters.get("P_ITEMS"));
        if (pItemsLiteral.isEmpty()) {
            String itemsJson = isNullString(parmaters.get("items"));
            if (itemsJson.isEmpty()) {
                List<WinnerProdDto> empty = new ArrayList<>();
                empty.add(new WinnerProdDto());
                return emptyWinnerResult("0", empty);
            }

            List<Object> items = objectMapper.readValue(itemsJson, new TypeReference<List<Object>>() {});
            pItemsLiteral = buildTypeIcodePriceTestArrayLiteral(items);
        }

        HashMap<String, Object> in_parmaters = new HashMap<>();
        in_parmaters.put("P_ITEMS", pItemsLiteral);

        List<WinnerProdDto> result = winnerMapper.winner_info(in_parmaters);
        
        if (result == null || result.isEmpty()) {
            result = new ArrayList<>();
            result.add(new WinnerProdDto());
            return emptyWinnerResult("0", result);
        }

        return okWinnerResult(result);
    }

    // ex1) GET /api/v1/b2bmall/winner_info_get?items=[{"icode":"WFHMGTS","price":10000000,"dome_code":"OWN"}]
    public WinnerResultDto getWinnerInfoGet_v3(Map<String, Object> parmaters, HttpServletResponse response) throws Exception{
        HttpCacheControl.setDefault(response);

        // GET에서는 items가 List로 들어오지 않음(쿼리스트링은 문자열).
        // - P_ITEMS: DB 함수 입력용 배열리터럴을 직접 전달(권장/가장 단순)
        // - items: JSON 문자열로 전달하면 서버에서 파싱 후 배열리터럴 생성
        String pItemsLiteral = isNullString(parmaters.get("P_ITEMS"));
        if (pItemsLiteral.isEmpty()) {
            String itemsJson = isNullString(parmaters.get("items"));
            if (itemsJson.isEmpty()) {
                List<WinnerProdDto> empty = new ArrayList<>();
                empty.add(new WinnerProdDto());
                return emptyWinnerResult("0", empty);
            }

            List<Object> items = objectMapper.readValue(itemsJson, new TypeReference<List<Object>>() {});
            pItemsLiteral = buildTypeIcodePriceTestArrayLiteral(items);
        }

        HashMap<String, Object> in_parmaters = new HashMap<>();
        in_parmaters.put("P_ITEMS", pItemsLiteral);

        List<WinnerProdDto> result = winnerMapper.winner_info_v3(in_parmaters);
        
        if (result == null || result.isEmpty()) {
            result = new ArrayList<>();
            result.add(new WinnerProdDto());
            return emptyWinnerResult("0", result);
        }

        return okWinnerResult(result);
    }

    /**
     * post 방식인데 위에 get방식 써서 거의 안씀
     */
    public WinnerResultDto getWinnerInfoPost(Map<String, Object> parmaters){
        Object itemsObj = parmaters.get("items");
        if (!(itemsObj instanceof List)) {
            List<WinnerProdDto> empty = new ArrayList<>();
            empty.add(new WinnerProdDto());
            return emptyWinnerResult("0", empty);
        }

        @SuppressWarnings("unchecked")
        List<Object> items = (List<Object>) itemsObj;
        String pItemsLiteral = buildTypeIcodePriceTestArrayLiteral(items);

        HashMap<String, Object> in_parmaters = new HashMap<>();
        in_parmaters.put("P_ITEMS", pItemsLiteral);

        List<WinnerProdDto> result = winnerMapper.winner_info(in_parmaters);
        if (result == null || result.isEmpty()) {
            result = new ArrayList<>();
            result.add(new WinnerProdDto());
            return emptyWinnerResult("0", result);
        }

        return okWinnerResult(result);
    }

    // GET /api/v1/b2bmall/winner_group_id_get?groupId=123
    // GET /api/v1/b2bmall/winner_group_id_get?groupId=123,111
    // GET /api/v1/b2bmall/winner_group_id_get?groupIds=123,111
    // GET /api/v1/b2bmall/winner_group_id_get?pGroupId=[123,111]
    public WinnerResultDto getWinnerGroupIdGet(Map<String, Object> parmaters, HttpServletResponse response) throws Exception{
        HttpCacheControl.setDefault(response);  

        List<Long> groupIds = extractGroupIds(parmaters);
        if (groupIds.isEmpty()) {
            List<WinnerProdDto> empty = new ArrayList<>();
            empty.add(new WinnerProdDto());
            return emptyWinnerResult("그룹 아이디 못발견함.", empty);
        }

        List<WinnerProdDto> result = new ArrayList<>();
        for (Long groupId : groupIds) {
            if (groupId == null) continue;
            List<WinnerProdDto> partial = winnerMapper.winner_group_id(groupId);
            if (partial != null && !partial.isEmpty()) {
                result.addAll(partial);
            }
        }

        if (result == null || result.isEmpty()) {
            result = new ArrayList<>();
            result.add(new WinnerProdDto());
            return emptyWinnerResult("결과 없습니다.", result);
        }

        return okWinnerResult(result);

    }


    // ex1) [330341,330342]
    // ex2) {"pGroupId": [330341,330342]}
    // ex3) { "groupId": 123 } { "p_group_id": 123 } {""pGroupId"":123}
    // post 방식 group id로 리스트 조회 위에꺼 get 방식사용해서 안씀
    public WinnerResultDto getWinnerGroupIdPost(JsonNode body){
        List<Long> groupIds = extractGroupIds(body);
        if (groupIds.isEmpty()) {
            List<WinnerProdDto> empty = new ArrayList<>();
            empty.add(new WinnerProdDto());
            return emptyWinnerResult("그룹 아이디 못발견함.", empty);
        }

        List<WinnerProdDto> result = new ArrayList<>();
        for (Long groupId : groupIds) {
            if (groupId == null) continue;
            List<WinnerProdDto> partial = winnerMapper.winner_group_id(groupId);
            if (partial != null && !partial.isEmpty()) {
                result.addAll(partial);
            }
        }

        if (result == null || result.isEmpty()) {
            result = new ArrayList<>();
            result.add(new WinnerProdDto());
            return emptyWinnerResult("결과 없습니다.", result);
        }

        return okWinnerResult(result);
    }

    /** total_count/total_page 0 + current_page 1 인 빈/실패 응답 */
    private WinnerResultDto emptyWinnerResult(String message, List<WinnerProdDto> items) {
        return WinnerResultDto.builder()
                            .total_count("0")
                            .total_page("0")
                            .current_page("1")
                            .message(message)
                            .items(items)
                            .build();
    }

    /** 성공 응답 반환 */
    private WinnerResultDto okWinnerResult(List<WinnerProdDto> items) {
        return WinnerResultDto.builder()
                            .total_count(isNullString(items.size()))
                            .total_page("1")
                            .current_page("1")
                            .message("1")
                            .items(items)
                            .build();
    }

    private String buildTypeIcodePriceTestArrayLiteral(List<Object> rawItems) {
        // PostgreSQL composite array literal 예: {"(WFHMGTS,10000000,)","(52649383,10000000,SHOP)"} 
        StringBuilder sb = new StringBuilder();
        sb.append("{");

        boolean first = true;
        for (Object o : rawItems) {
            if (!(o instanceof Map)) continue;
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) o;

            String icode = isNullString(m.getOrDefault("icode", m.get("ICODE")));
            String price = isNullString(m.getOrDefault("price", m.get("PRICE")));
            String dome = isNullString(m.getOrDefault("dome_code", m.getOrDefault("DOME_CODE", m.get("domeCode"))));

            if (icode.isEmpty() || price.isEmpty()) continue;

            if (!first) sb.append(",");
            first = false;

            sb.append("\"(")
                    .append(escapePgCompositeField(icode))
                    .append(",")
                    .append(escapePgCompositeField(price))
                    .append(",")
                    .append(escapePgCompositeField(dome))
                    .append(")\"");
        }

        sb.append("}");
        return sb.toString();
    }

    private String isNullString(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v);
        return "null".equalsIgnoreCase(s) ? "" : s.trim();
    }

    private String escapePgCompositeField(String v) {
        if (v == null) return "";
        // Used inside a quoted composite literal string: "(a,b,c)"
        return v.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private Long extractSingleGroupId(JsonNode body) {
        if (body == null || body.isNull()) return null;

        // body = 123
        if (body.isNumber() || body.isTextual()) {
            try {
                return new Long(body.asText().trim());
            } catch (Exception ignored) {
                return null;
            }
        }

        // body = { "groupId": 123 } or { "p_group_id": 123 }
        JsonNode n = body.get("groupId");
        if (n == null) n = body.get("p_group_id");
        if (n == null) n = body.get("pGroupId");
        if (n == null || n.isNull()) return null;

        try {
            return new Long(n.asText().trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private List<Long> extractGroupIds(JsonNode body) {
        List<Long> out = new ArrayList<>();
        if (body == null || body.isNull()) return out;

        // case 1) body = [ {groupId:..}, {groupId:..} ] or [123,111]
        if (body.isArray()) {
            for (JsonNode n : body) {
                Long gid = extractSingleGroupId(n);
                if (gid != null) out.add(gid);
            }
            return out;
        }

        JsonNode arr = body.get("pGroupId");
        if (arr != null && arr.isArray()) {
            for (JsonNode n : arr) {
                try {
                    out.add(new Long(n.asText()));
                } catch (Exception ignored) {}
            }
            return out;
        }

        // case 2) body = 123 or {groupId:123}
        Long single = extractSingleGroupId(body);
        if (single != null) out.add(single);
        return out;
    }

    // GET querystring용
    // 지원 예:
    // - ?groupId=123
    // - ?groupId=123,111
    // - ?groupIds=123,111
    // - ?pGroupId=[123,111]
    // - ?p_group_id=123
    private List<Long> extractGroupIds(Map<String, Object> params) {
        List<Long> out = new ArrayList<>();
        if (params == null || params.isEmpty()) return out;

        String raw = isNullString(params.get("groupIds"));
        if (raw.isEmpty()) raw = isNullString(params.get("groupId"));
        if (raw.isEmpty()) raw = isNullString(params.get("p_group_id"));
        if (raw.isEmpty()) raw = isNullString(params.get("pGroupId"));

        if (raw.isEmpty()) return out;

        String trimmed = raw.trim();

         // JSON 배열 문자열: [123,111]
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                List<Long> parsed = objectMapper.readValue(trimmed, new TypeReference<List<Long>>() {});
                if (parsed != null) {
                    for (Long v : parsed) {
                        if (v != null) out.add(v);
                    }
                }
                return out;
            } catch (Exception ignored) {
                // fallthrough to CSV parse
            }
        }

        // CSV: 123,111
        for (String part : trimmed.split(",")) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            try {
                out.add(Long.parseLong(p));
            } catch (Exception ignored) {
            }
        }

        return out;
    }
}