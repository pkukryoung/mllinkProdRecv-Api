package kdjsystem.mllink.api;

import com.fasterxml.jackson.databind.JsonNode;
import kdjsystem.mllink.dto.b2bmall.ProductResultDto;
import kdjsystem.mllink.dto.b2bmall.WinnerResultDto;
import kdjsystem.mllink.web.HttpCacheControl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Map;

/**
 * {@code /api/cache/v1/b2bmall/} : B2BMall API와 동일 동작 + {@code proxy_cache}/CDN용 Cache-Control.
 * Nginx 예: {@code location ^~ /api/cache/ { proxy_cache ...; proxy_pass http://app; }}
 */
@RestController
@RequiredArgsConstructor
@Slf4j
@Validated
@RequestMapping("/api/cache/v1/b2bmall/")
public class B2BMallCacheProxyController {

    private final B2BMallController delegate;

    @PostMapping("find_keyset")
    public ProductResultDto find_keyset(@RequestBody @Valid Map<String, Object> parmaters,
                                        HttpServletResponse response) {
        ProductResultDto dto = delegate.find_keyset(parmaters);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @GetMapping("find_keyset_get")
    public ProductResultDto find_keyset_get(@RequestParam Map<String, Object> parmaters,
                                            HttpServletResponse response) {
        ProductResultDto dto = delegate.find_keyset_get(parmaters, response);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @PostMapping("find_winner_keyset")
    public ProductResultDto find_winner_keyset(@RequestBody @Valid Map<String, Object> parmaters,
                                                 HttpServletResponse response) {
        ProductResultDto dto = delegate.find_winner_keyset(parmaters);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @GetMapping("find_winner_keyset_get")
    public ProductResultDto find_winner_keyset_get(@RequestParam Map<String, Object> parmaters,
                                                   HttpServletResponse response) {
        ProductResultDto dto = delegate.find_winner_keyset_get(parmaters, response);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @PostMapping("updatefind")
    public ProductResultDto updatefind(@RequestBody @Valid Map<String, Object> parmaters,
                                       HttpServletResponse response) {
        ProductResultDto dto = delegate.updatefind(parmaters);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @PostMapping("updatefind_keyset")
    public ProductResultDto updatefind_keyset(@RequestBody @Valid Map<String, Object> parmaters,
                                              HttpServletResponse response) {
        ProductResultDto dto = delegate.updatefind_keyset(parmaters);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @GetMapping("updatefind_keyset_get")
    public ProductResultDto updatefind_keyset_get(@RequestParam Map<String, Object> parmaters,
                                                    HttpServletResponse response) {
        ProductResultDto dto = delegate.updatefind_keyset_get(parmaters, response);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @PostMapping("winner_info")
    public WinnerResultDto winner_info(@RequestBody @Valid Map<String, Object> parmaters,
                                       HttpServletResponse response) {
        WinnerResultDto dto = delegate.winner_info(parmaters);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @GetMapping("winner_info_get")
    public WinnerResultDto winner_info_get(@RequestParam Map<String, Object> parmaters,
                                           HttpServletResponse response) {
        WinnerResultDto dto = delegate.winner_info_get(parmaters, response);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @PostMapping("winner_group_id")
    public WinnerResultDto winner_group_id(@RequestBody JsonNode body,
                                           HttpServletResponse response) {
        WinnerResultDto dto = delegate.winner_group_id(body);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }

    @GetMapping("winner_group_id_get")
    public WinnerResultDto winner_group_id_get(@RequestParam Map<String, Object> parmaters,
                                               HttpServletResponse response) {
        WinnerResultDto dto = delegate.winner_group_id_get(parmaters, response);
        HttpCacheControl.setProxyCache(response);
        return dto;
    }
}
