package kdjsystem.mllink.mapper;

import kdjsystem.mllink.dto.b2bmall.ProductItemDto;
import kdjsystem.mllink.dto.b2bmall.ProductResultDto;
import kdjsystem.mllink.dto.b2bmall.WinnerProdDto;
import kdjsystem.mllink.dto.b2bmall.CheckResultDto;

import org.apache.ibatis.annotations.*;
import org.apache.ibatis.mapping.StatementType;

import java.util.List;
import java.util.Map;

@Mapper
public interface WinnerMapper {

    @Select("select * " +
            "from mlinkdw.fn_find_winner_info_pair( " +
            "  #{P_ITEMS, mode=IN, jdbcType=VARCHAR, javaType=String}::mlinkdw.type_icode_price_dome[] " +
            ")")
    @Options(statementType = StatementType.CALLABLE)
    List<WinnerProdDto> winner_info(Map<String, Object> parameters);

    @Select("select * " +
    "from mlinkdw.fn_find_winner_info_pair_v3( " +
    "  #{P_ITEMS, mode=IN, jdbcType=VARCHAR, javaType=String}::mlinkdw.type_icode_price_dome[] " +
    ")")
    @Options(statementType = StatementType.CALLABLE)
    List<WinnerProdDto> winner_info_v3(Map<String, Object> parameters);

    @Select("select * from mlinkdw.fn_find_winner_group_id_test(#{p_group_id})")
    @Options(statementType = StatementType.CALLABLE)
    List<WinnerProdDto> winner_group_id(@Param("p_group_id") Long groupId);

}