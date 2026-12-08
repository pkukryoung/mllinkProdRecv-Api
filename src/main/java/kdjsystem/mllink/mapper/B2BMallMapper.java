package kdjsystem.mllink.mapper;

import kdjsystem.mllink.dto.b2bmall.ProductItemDto;

import org.apache.ibatis.annotations.*;
import org.apache.ibatis.mapping.StatementType;

import java.util.List;
import java.util.Map;

@Mapper
public interface B2BMallMapper {

    @Select("{ call YWAPI_PRODUCTS_COUNT_SUPPLY ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String }) }"
    )
    @Options(statementType = StatementType.CALLABLE)
    Integer count(Map<String, Object> parameters);

    @Select("{ call YWAPI_PRODUCTS_COUNT_HFOODANDMEDICAL_SUPPLY( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_MEDICAL, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_H_FOOD, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String }) }"
    )
    @Options(statementType = StatementType.CALLABLE)
    Integer countHFoodAndMedical(Map<String, Object> parameters);

    @Select(" select * from YWAPI_PRODUCTS_LIST_KEYSET_SUPPLY ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_LAST_REG_DATETIME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LAST_ICODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIMIT, mode=IN, jdbcType=NUMERIC, javaType=Integer })")

    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> find_keyset(Map<String, Object> parameters);

    @Select(" select * from YWAPI_PRODUCTS_LIST_HFOODANDMEDICAL_KEYSET_SUPPLY ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_MEDICAL, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_H_FOOD, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_LAST_REG_DATETIME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LAST_ICODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIMIT, mode=IN, jdbcType=NUMERIC, javaType=Integer })")

    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> findHFoodAndMedical_keyset(Map<String, Object> parameters);

    @Select("{ call YWAPI_PRODUCTS_COUNT_WINNER_SUPPLY ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String }) }"
    )
    @Options(statementType = StatementType.CALLABLE)
    Integer countWinner(Map<String, Object> parameters);

    @Select("{ call YWAPI_PRODUCTS_COUNT_HFOODANDMEDICAL_WINNER_SUPPLY( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_MEDICAL, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_H_FOOD, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String }) }"
    )
    @Options(statementType = StatementType.CALLABLE)
    Integer countHFoodAndMedicalWinner(Map<String, Object> parameters);

    @Select(" select * from YWAPI_PRODUCTS_LIST_WINNER_KEYSET_SUPPLY ( " +
                    "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
                    "#{V_LAST_REG_DATETIME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_LAST_ICODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_LIMIT, mode=IN, jdbcType=NUMERIC, javaType=Integer })")
    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> findWinnerKeyset(Map<String, Object> parameters);

    @Select(" select * from YWAPI_PRODUCTS_LIST_HFOODANDMEDICAL_WINNER_KEYSET_SUPPLY ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_CID_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ES_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_MIN_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_MAX_AMOUNT, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_DELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MIN, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_RDELIVERY_AMOUNT_MAX, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_IS_OVERSEAS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIST_OPTION_USE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_M_CODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ICODE_ARR, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_Q, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_TAX, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_RETURN, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_LIMIT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_TYPE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_ADULT, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_STATUS, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_MEDICAL, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_IS_H_FOOD, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_VENDER_GRADE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_DELIVERY_AVG, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer },  \n" +
            "#{V_LAST_REG_DATETIME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LAST_ICODE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_LIMIT, mode=IN, jdbcType=NUMERIC, javaType=Integer })")
    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> findHFoodAndMedicalWinnerKeyset(Map<String, Object> parameters);


    @Select("select * from YWAPI_PRODUCTS_UPLIST ( " +
                    "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
                    "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer })"
    )
    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> updatefind(Map<String, Object> parameters);

    @Select("select * from YWAPI_PRODUCTS_UPLIST_KEYSET ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer }, \n" +
            "#{V_LAST_UP_DATETIME, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_LAST_ICODE, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_LIMIT, mode=IN, jdbcType=NUMERIC, javaType=Integer })"
    )
    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> updatefind_keyset(Map<String, Object> parameters);

    @Select("select * from YWAPI_PRODUCTS_UPLIST_HFOODANDMEDICAL ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer })"
    )
    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> updatefindHFoodAndMedical(Map<String, Object> parameters);

    @Select("select * from YWAPI_PRODUCTS_UPLIST_HFOODANDMEDICAL_KEYSET ( " +
            "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
            "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_PAGE, mode=IN, jdbcType=NUMERIC, javaType=Integer }, \n" +
            "#{V_LAST_UP_DATETIME, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_LAST_ICODE, mode=IN, jdbcType=VARCHAR, javaType=String }, \n" +
            "#{V_LIMIT, mode=IN, jdbcType=NUMERIC, javaType=Integer })"
    )
    @Options(statementType = StatementType.CALLABLE)
    List<ProductItemDto> updatefindHFoodAndMedical_keyset(Map<String, Object> parameters);

    @Select("{ CALL YWAPI_PRODUCTS_UPCOUNT ( " +
                    "#{V_DOME, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_SDATE, mode=IN, jdbcType=VARCHAR, javaType=String },  \n" +
                    "#{V_EDATE, mode=IN, jdbcType=VARCHAR, javaType=String }) }"
    )
    @Options(statementType = StatementType.CALLABLE, timeout = 300) // 2026-12-02: itsm2 복제본 콜드캐시 대응(기존 25초는 콜드 읽기 1분+보다 짧아 매번 타임아웃, 최대 5분까지 허용)
    Integer updatecount(Map<String, Object> parameters);

}
