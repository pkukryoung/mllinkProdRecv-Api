package kdjsystem.mllink.dto.b2bmall;

import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;

@Data
public class WinnerProdDto {
    // winner_info용 컬럼 매핑 (fn_find_winner_info_pair_test3)
    private BigInteger group_id;
    private String icode;
    private BigDecimal input_price;
    private String input_name;
    private String dome_code;
    private String winner_icode;
    private BigDecimal winner_price;
    private String winner_name;
    private String vender_grade;
    private String img_url;
    private String content;
    private BigDecimal delivery_avg; 
}

