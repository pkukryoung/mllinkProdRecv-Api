package kdjsystem.mllink.config.security;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.penta.scpdb.ScpDbAgent;

@Component
public class ScpContext {
    private static String iniPath;

    @Value("${damo.scpdb.iniPath}")
    private String iniPathValue;

    @PostConstruct
    private void init() {
        iniPath = iniPathValue;
    }

    public static String getIniPath() {
        return iniPath;
    }

    public static ScpDbAgent getAgent() {
        return new ScpDbAgent();
    }

    public static String encValue(String value) {
        return value == null ? null : getAgent().ScpEncB64(ScpContext.getIniPath(), "KEY1", value);
    }

    public static String decValue(String value) {
        return value == null ? null : getAgent().ScpDecB64(ScpContext.getIniPath(), "KEY1", value);
    }

    public static String hashValue(String value) {
        return value == null ? null : getAgent().ScpHashB64(ScpContext.getIniPath(), 71, value);
    }

}
