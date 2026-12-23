package kdjsystem.mllink.config.datasource;

/**
 * 현재 스레드의 DB 연결 대상. YWAPI 조회(B2BMallMapper) 동안만 true 가 되어 원본(primary) 연결을 쓴다.
 */
public final class DbRoute {
    private static final ThreadLocal<Boolean> YWAPI = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private DbRoute() {
    }

    public static boolean ywapi() {
        return YWAPI.get();
    }

    /** 설정하고 이전 값을 돌려준다(finally 에서 restore 로 되돌린다) */
    static boolean enterYwapi() {
        boolean previous = YWAPI.get();
        YWAPI.set(Boolean.TRUE);
        return previous;
    }

    static void restore(boolean previous) {
        if (previous) YWAPI.set(Boolean.TRUE);
        else YWAPI.remove();
    }
}
