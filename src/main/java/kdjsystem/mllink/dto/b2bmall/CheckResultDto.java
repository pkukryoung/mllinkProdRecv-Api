package kdjsystem.mllink.dto.b2bmall;

import lombok.Data;

@Data
public class CheckResultDto {
    private int existsFlag;  // 0 or 1
    private int cnt;
}