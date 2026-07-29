package kdjsystem.mllink.web;

import javax.servlet.http.HttpServletResponse;

/**
 * API 응답 Cache-Control 기본값 (브라우저·프록시 저장 비활성).
 */
public final class HttpCacheControl {

    /** 기본: 저장하지 않음 */
    public static final String CACHE_CONTROL_DEFAULT = "no-store";

    /**
     * Nginx {@code proxy_cache} / CDN(Cloudflare 등)용.
     * 브라우저는 짧게, 엣지는 길게 캐시하도록 {@code s-maxage} 사용.
     */
    public static final String CACHE_CONTROL_PROXY_6H = "public, max-age=60, s-maxage=21600"; //6시간 cache 적용
    public static final String CACHE_CONTROL_PROXY = "public, max-age=60, s-maxage=3600"; //1시간 cache 적용

    private HttpCacheControl() {
    }

    public static void setDefault(HttpServletResponse response) {
        if (response != null) {
            response.setHeader("Cache-Control", CACHE_CONTROL_DEFAULT);
        }
    }

    /** {@code /api/cache/...} 1시간 cache 적용: 위임 핸들러 실행 후 호출해 Cache-Control을 덮어씀 */
    public static void setProxyCache(HttpServletResponse response) {
        if (response != null) {
            response.setHeader("Cache-Control", CACHE_CONTROL_PROXY);
        }
    }

    /** {@code /api/cache/...} 6시간 cache 적용: 위임 핸들러 실행 후 호출해 Cache-Control을 덮어씀 */
    public static void setProxyCache6H(HttpServletResponse response) {
        if (response != null) {
            response.setHeader("Cache-Control", CACHE_CONTROL_PROXY_6H);
        }
    }
}
