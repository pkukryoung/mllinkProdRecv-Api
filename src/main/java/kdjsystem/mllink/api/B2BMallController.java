package kdjsystem.mllink.api;

import kdjsystem.mllink.dto.b2bmall.ProductItemDto;
import kdjsystem.mllink.dto.b2bmall.WinnerResultDto;
import kdjsystem.mllink.dto.b2bmall.ProductResultDto;
import kdjsystem.mllink.exception.ProductUpdateUnavailableException;
import kdjsystem.mllink.mapper.B2BMallMapper;
import kdjsystem.mllink.web.HttpCacheControl;
import kdjsystem.mllink.service.WinnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

@RestController
@RequiredArgsConstructor
@Slf4j
@Validated
@RequestMapping("/api/v1/b2bmall/")
public class B2BMallController {
    final B2BMallMapper b2BMallMapper;
    final ObjectMapper objectMapper;
    private final WinnerService winnerService;

    // Shared by the three update routes and their cache aliases.
    // 2026-12-02: permits 1->2 + short wait instead of instant-reject - large catalogs (hundreds of pages)
    // were hitting this guard repeatedly just from their own call volume, not actual overload.
    private final Semaphore productUpdateRequests = new Semaphore(15);
    private static final long PRODUCT_UPDATE_ACQUIRE_WAIT_SECONDS = 8;

    private ProductResultDto executeProductUpdate(Supplier<ProductResultDto> query) {
        boolean acquired;
        try {
            acquired = productUpdateRequests.tryAcquire(PRODUCT_UPDATE_ACQUIRE_WAIT_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ProductUpdateUnavailableException("?곹뭹 ?섏젙?ы빆 議고쉶媛 ?쇱옟?⑸땲?? ?좎떆 ???ㅼ떆 ?쒕룄??二쇱꽭??");
        }
        if (!acquired) {
            throw new ProductUpdateUnavailableException("?곹뭹 ?섏젙?ы빆 議고쉶媛 ?쇱옟?⑸땲?? ?좎떆 ???ㅼ떆 ?쒕룄??二쇱꽭??");
        }

        try {
            return query.get();
        } catch (Exception failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException && "57014".equals(((SQLException) cause).getSQLState())) {
                    log.warn("Product update query canceled (SQLSTATE 57014)");
                    throw new ProductUpdateUnavailableException("?곹뭹 ?섏젙?ы빆 議고쉶 ?쒓컙??珥덇낵?섏뿀?듬땲?? ?좎떆 ???ㅼ떆 ?쒕룄??二쇱꽭??");
                }
            }
            return ProductResultDto.builder().message(failure.getMessage()).build();
        } finally {
            productUpdateRequests.release();
        }
    }
    
    public String isNullString(Object val){
        return (val ==null)?"" :val.toString();
    }

    public Integer isNullIntParse(Object val){

        try{
            return Integer.parseInt(val.toString());
        }catch (Exception ex){
            return 0;
        }
    }

    @PostMapping("find_keyset")
    public ProductResultDto find_keyset(@RequestBody @Valid Map<String, Object> parmaters) {
        try {
            //update
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_CID_TYPE", isNullString(parmaters.get("V_CID_TYPE")));
            in_parmaters.put("V_ES_CODE", isNullString(parmaters.get("V_ES_CODE")));
            in_parmaters.put("V_MIN_AMOUNT", isNullIntParse(parmaters.get("V_MIN_AMOUNT")));
            in_parmaters.put("V_MAX_AMOUNT", isNullIntParse(parmaters.get("V_MAX_AMOUNT")));
            in_parmaters.put("V_DELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MIN")));//諛곗넚鍮?
            in_parmaters.put("V_DELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MAX")));//諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MIN")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MAX")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_IS_OVERSEAS", isNullString(parmaters.get("V_IS_OVERSEAS")));//?댁쇅吏곷같?≪쑀臾?
            in_parmaters.put("V_LIST_OPTION_USE", isNullString(parmaters.get("V_LIST_OPTION_USE")));//?듭뀡?좊Т
            in_parmaters.put("V_VENDER_M_CODE_TYPE", isNullString(parmaters.get("V_VENDER_M_CODE_TYPE")));
            in_parmaters.put("V_VENDER_M_CODE", isNullString(parmaters.get("V_VENDER_M_CODE")));
            in_parmaters.put("V_ICODE_TYPE", isNullString(parmaters.get("V_ICODE_TYPE")));
            in_parmaters.put("V_ICODE_ARR", isNullString(parmaters.get("V_ICODE_ARR")));
            in_parmaters.put("V_Q", isNullString(parmaters.get("V_Q")));
            in_parmaters.put("V_IS_TAX", isNullString(parmaters.get("V_IS_TAX")));
            in_parmaters.put("V_IS_RETURN", isNullString(parmaters.get("V_IS_RETURN")));
            in_parmaters.put("V_IS_LIMIT", isNullString(parmaters.get("V_IS_LIMIT")));
            in_parmaters.put("V_DELIVERY_TYPE", isNullString(parmaters.get("V_DELIVERY_TYPE")));
            in_parmaters.put("V_ADULT", isNullString(parmaters.get("V_ADULT")));
            in_parmaters.put("V_STATUS", isNullString(parmaters.get("V_STATUS")));
            in_parmaters.put("V_IS_MEDICAL", isNullString(parmaters.get("V_IS_MEDICAL")));
            in_parmaters.put("V_IS_H_FOOD", isNullString(parmaters.get("V_IS_H_FOOD")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));
            in_parmaters.put("V_VENDER_GRADE", isNullString(parmaters.get("V_VENDER_GRADE")));
            in_parmaters.put("V_DELIVERY_AVG", isNullString(parmaters.get("V_DELIVERY_AVG")));

            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0;
            int limit = 1000;

            if (page == 1) {
                if (isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                    totalcount = b2BMallMapper.countHFoodAndMedical(in_parmaters);
                } else {
                    totalcount = b2BMallMapper.count(in_parmaters);
                }
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount)/1000);
            }

            String lastRegDatetime = isNullString(parmaters.get("V_LAST_REG_DATETIME"));
            String lastIcode = isNullString(parmaters.get("V_LAST_ICODE"));
            in_parmaters.put("V_LAST_REG_DATETIME", lastRegDatetime.isEmpty() ? null : lastRegDatetime);
            in_parmaters.put("V_LAST_ICODE", lastIcode.isEmpty() ? null : lastIcode);
            in_parmaters.put("V_LIMIT", limit);

            List<ProductItemDto>  items;
            if (isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                items = b2BMallMapper.findHFoodAndMedical_keyset(in_parmaters);
            } else {
                items = b2BMallMapper.find_keyset(in_parmaters);
            }

            boolean hasNext = false;

            if (items.size() > limit) {
                hasNext = true;
                items = items.subList(0, limit);
            }

            String nextRegDatetime = null;
            String nextIcode = null;

            if (!items.isEmpty()) {
                ProductItemDto last = items.get(items.size() - 1);
                nextRegDatetime = last.getReg_datetime();
                nextIcode = last.getIcode();
            }

            if (items == null || items.size() == 0) {
                items = new ArrayList<>();
                items.add(new ProductItemDto());

                return ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            } else {
                return ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            }

        } catch (Exception ex) {
            return ProductResultDto.builder()
                    .message(ex.getMessage())
                    .build();
        }
    }

    @GetMapping("find_keyset_get")
    public ProductResultDto find_keyset_get(@RequestParam Map<String, Object> parmaters,
                                            HttpServletResponse response) {
        try {
            HttpCacheControl.setDefault(response);
            //update
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_CID_TYPE", isNullString(parmaters.get("V_CID_TYPE")));
            in_parmaters.put("V_ES_CODE", isNullString(parmaters.get("V_ES_CODE")));
            in_parmaters.put("V_MIN_AMOUNT", isNullIntParse(parmaters.get("V_MIN_AMOUNT")));
            in_parmaters.put("V_MAX_AMOUNT", isNullIntParse(parmaters.get("V_MAX_AMOUNT")));
            in_parmaters.put("V_DELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MIN")));//諛곗넚鍮?
            in_parmaters.put("V_DELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MAX")));//諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MIN")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MAX")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_IS_OVERSEAS", isNullString(parmaters.get("V_IS_OVERSEAS")));//?댁쇅吏곷같?≪쑀臾?
            in_parmaters.put("V_LIST_OPTION_USE", isNullString(parmaters.get("V_LIST_OPTION_USE")));//?듭뀡?좊Т
            in_parmaters.put("V_VENDER_M_CODE_TYPE", isNullString(parmaters.get("V_VENDER_M_CODE_TYPE")));
            in_parmaters.put("V_VENDER_M_CODE", isNullString(parmaters.get("V_VENDER_M_CODE")));
            in_parmaters.put("V_ICODE_TYPE", isNullString(parmaters.get("V_ICODE_TYPE")));
            in_parmaters.put("V_ICODE_ARR", isNullString(parmaters.get("V_ICODE_ARR")));
            in_parmaters.put("V_Q", isNullString(parmaters.get("V_Q")));
            in_parmaters.put("V_IS_TAX", isNullString(parmaters.get("V_IS_TAX")));
            in_parmaters.put("V_IS_RETURN", isNullString(parmaters.get("V_IS_RETURN")));
            in_parmaters.put("V_IS_LIMIT", isNullString(parmaters.get("V_IS_LIMIT")));
            in_parmaters.put("V_DELIVERY_TYPE", isNullString(parmaters.get("V_DELIVERY_TYPE")));
            in_parmaters.put("V_ADULT", isNullString(parmaters.get("V_ADULT")));
            in_parmaters.put("V_STATUS", isNullString(parmaters.get("V_STATUS")));
            in_parmaters.put("V_IS_MEDICAL", isNullString(parmaters.get("V_IS_MEDICAL")));
            in_parmaters.put("V_IS_H_FOOD", isNullString(parmaters.get("V_IS_H_FOOD")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));
            in_parmaters.put("V_VENDER_GRADE", isNullString(parmaters.get("V_VENDER_GRADE")));
            in_parmaters.put("V_DELIVERY_AVG", isNullString(parmaters.get("V_DELIVERY_AVG")));

            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0;
            int limit = 1000;

            if (page == 1) {
                if (isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                    totalcount = b2BMallMapper.countHFoodAndMedical(in_parmaters);
                } else {
                    totalcount = b2BMallMapper.count(in_parmaters);
                }
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount)/1000);
            }

            String lastRegDatetime = isNullString(parmaters.get("V_LAST_REG_DATETIME"));
            String lastIcode = isNullString(parmaters.get("V_LAST_ICODE"));
            in_parmaters.put("V_LAST_REG_DATETIME", lastRegDatetime.isEmpty() ? null : lastRegDatetime);
            in_parmaters.put("V_LAST_ICODE", lastIcode.isEmpty() ? null : lastIcode);
            in_parmaters.put("V_LIMIT", limit);

            List<ProductItemDto>  items;
            if (isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                items = b2BMallMapper.findHFoodAndMedical_keyset(in_parmaters);
            } else {
                items = b2BMallMapper.find_keyset(in_parmaters);
            }

            boolean hasNext = false;

            if (items.size() > limit) {
                hasNext = true;
                items = items.subList(0, limit);
            }

            String nextRegDatetime = null;
            String nextIcode = null;

            if (!items.isEmpty()) {
                ProductItemDto last = items.get(items.size() - 1);
                nextRegDatetime = last.getReg_datetime();
                nextIcode = last.getIcode();
            }

            if (items == null || items.size() == 0) {
                items = new ArrayList<>();
                items.add(new ProductItemDto());

                return ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            } else {
                return ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            }

        } catch (Exception ex) {
            return ProductResultDto.builder()
                    .message(ex.getMessage())
                    .build();
        }
    }

    @PostMapping("find_winner_keyset")
    public ProductResultDto find_winner_keyset(@RequestBody @Valid Map<String, Object> parmaters)
    {
        try {
            //update
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_CID_TYPE", isNullString(parmaters.get("V_CID_TYPE")));
            in_parmaters.put("V_ES_CODE", isNullString(parmaters.get("V_ES_CODE")));
            in_parmaters.put("V_MIN_AMOUNT", isNullIntParse(parmaters.get("V_MIN_AMOUNT")));
            in_parmaters.put("V_MAX_AMOUNT", isNullIntParse(parmaters.get("V_MAX_AMOUNT")));
            in_parmaters.put("V_DELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MIN")));//諛곗넚鍮?
            in_parmaters.put("V_DELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MAX")));//諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MIN")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MAX")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_IS_OVERSEAS", isNullString(parmaters.get("V_IS_OVERSEAS")));//?댁쇅吏곷같?≪쑀臾?
            in_parmaters.put("V_LIST_OPTION_USE", isNullString(parmaters.get("V_LIST_OPTION_USE")));//?듭뀡?좊Т
            in_parmaters.put("V_VENDER_M_CODE_TYPE", isNullString(parmaters.get("V_VENDER_M_CODE_TYPE")));
            in_parmaters.put("V_VENDER_M_CODE", isNullString(parmaters.get("V_VENDER_M_CODE")));
            in_parmaters.put("V_ICODE_TYPE", isNullString(parmaters.get("V_ICODE_TYPE")));
            in_parmaters.put("V_ICODE_ARR", isNullString(parmaters.get("V_ICODE_ARR")));
            in_parmaters.put("V_Q", isNullString(parmaters.get("V_Q")));
            in_parmaters.put("V_IS_TAX", isNullString(parmaters.get("V_IS_TAX")));
            in_parmaters.put("V_IS_RETURN", isNullString(parmaters.get("V_IS_RETURN")));
            in_parmaters.put("V_IS_LIMIT", isNullString(parmaters.get("V_IS_LIMIT")));
            in_parmaters.put("V_DELIVERY_TYPE", isNullString(parmaters.get("V_DELIVERY_TYPE")));
            in_parmaters.put("V_ADULT", isNullString(parmaters.get("V_ADULT")));
            in_parmaters.put("V_STATUS", isNullString(parmaters.get("V_STATUS")));
            in_parmaters.put("V_IS_MEDICAL", isNullString(parmaters.get("V_IS_MEDICAL")));
            in_parmaters.put("V_IS_H_FOOD", isNullString(parmaters.get("V_IS_H_FOOD")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));
            in_parmaters.put("V_VENDER_GRADE", isNullString(parmaters.get("V_VENDER_GRADE")));
            in_parmaters.put("V_DELIVERY_AVG", isNullString(parmaters.get("V_DELIVERY_AVG")));

            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0; 
            int limit = 1000;

            if(page==1) {
                if(isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                    totalcount = b2BMallMapper.countHFoodAndMedicalWinner(in_parmaters);
                }else{
                    totalcount = b2BMallMapper.countWinner(in_parmaters);
                }
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount)/1000);

            }

            String lastRegDatetime = isNullString(parmaters.get("V_LAST_REG_DATETIME"));
            String lastIcode = isNullString(parmaters.get("V_LAST_ICODE"));
            in_parmaters.put("V_LAST_REG_DATETIME", lastRegDatetime.isEmpty() ? null : lastRegDatetime);
            in_parmaters.put("V_LAST_ICODE", lastIcode.isEmpty() ? null : lastIcode);
            in_parmaters.put("V_LIMIT", limit);

            List<ProductItemDto>  items;
            if(isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))){
                items = b2BMallMapper.findHFoodAndMedicalWinnerKeyset(in_parmaters);
            }else{
                items = b2BMallMapper.findWinnerKeyset(in_parmaters);
            }

            boolean hasNext = false;

            if (items.size() > limit) {
                hasNext = true;
                items = items.subList(0, limit);
            }

            String nextRegDatetime = null;
            String nextIcode = null;

            if (!items.isEmpty()) {
                ProductItemDto last = items.get(items.size() - 1);
                nextRegDatetime = last.getReg_datetime();
                nextIcode = last.getIcode();
            }
            
            if(items==null ||  items.size() == 0){
                items = new ArrayList<>();
                items.add(new ProductItemDto());
                return   ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            }else {
                return   ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            }

        }catch (Exception ex){
            return   ProductResultDto.builder()
                    .message(ex.getMessage()).build();

        }
    }

    // GET /api/v1/b2bmall/find_winner_keyset_get?... 
    @GetMapping("find_winner_keyset_get")
    public ProductResultDto find_winner_keyset_get(@RequestParam Map<String, Object> parmaters,
                                                   HttpServletResponse response)
    {
        try {
            HttpCacheControl.setDefault(response);
            //update
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_CID_TYPE", isNullString(parmaters.get("V_CID_TYPE")));
            in_parmaters.put("V_ES_CODE", isNullString(parmaters.get("V_ES_CODE")));
            in_parmaters.put("V_MIN_AMOUNT", isNullIntParse(parmaters.get("V_MIN_AMOUNT")));
            in_parmaters.put("V_MAX_AMOUNT", isNullIntParse(parmaters.get("V_MAX_AMOUNT")));
            in_parmaters.put("V_DELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MIN")));//諛곗넚鍮?
            in_parmaters.put("V_DELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_DELIVERY_AMOUNT_MAX")));//諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MIN", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MIN")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_RDELIVERY_AMOUNT_MAX", isNullIntParse(parmaters.get("V_RDELIVERY_AMOUNT_MAX")));//諛섑뭹諛곗넚鍮?
            in_parmaters.put("V_IS_OVERSEAS", isNullString(parmaters.get("V_IS_OVERSEAS")));//?댁쇅吏곷같?≪쑀臾?
            in_parmaters.put("V_LIST_OPTION_USE", isNullString(parmaters.get("V_LIST_OPTION_USE")));//?듭뀡?좊Т
            in_parmaters.put("V_VENDER_M_CODE_TYPE", isNullString(parmaters.get("V_VENDER_M_CODE_TYPE")));
            in_parmaters.put("V_VENDER_M_CODE", isNullString(parmaters.get("V_VENDER_M_CODE")));
            in_parmaters.put("V_ICODE_TYPE", isNullString(parmaters.get("V_ICODE_TYPE")));
            in_parmaters.put("V_ICODE_ARR", isNullString(parmaters.get("V_ICODE_ARR")));
            in_parmaters.put("V_Q", isNullString(parmaters.get("V_Q")));
            in_parmaters.put("V_IS_TAX", isNullString(parmaters.get("V_IS_TAX")));
            in_parmaters.put("V_IS_RETURN", isNullString(parmaters.get("V_IS_RETURN")));
            in_parmaters.put("V_IS_LIMIT", isNullString(parmaters.get("V_IS_LIMIT")));
            in_parmaters.put("V_DELIVERY_TYPE", isNullString(parmaters.get("V_DELIVERY_TYPE")));
            in_parmaters.put("V_ADULT", isNullString(parmaters.get("V_ADULT")));
            in_parmaters.put("V_STATUS", isNullString(parmaters.get("V_STATUS")));
            in_parmaters.put("V_IS_MEDICAL", isNullString(parmaters.get("V_IS_MEDICAL")));
            in_parmaters.put("V_IS_H_FOOD", isNullString(parmaters.get("V_IS_H_FOOD")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));
            in_parmaters.put("V_VENDER_GRADE", isNullString(parmaters.get("V_VENDER_GRADE")));
            in_parmaters.put("V_DELIVERY_AVG", isNullString(parmaters.get("V_DELIVERY_AVG")));

            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0;
            int limit = 1000;

            if(page==1) {
                if(isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                    totalcount = b2BMallMapper.countHFoodAndMedicalWinner(in_parmaters);
                }else{
                    totalcount = b2BMallMapper.countWinner(in_parmaters);
                }
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount)/1000);

            }

            String lastRegDatetime = isNullString(parmaters.get("V_LAST_REG_DATETIME"));
            String lastIcode = isNullString(parmaters.get("V_LAST_ICODE"));
            in_parmaters.put("V_LAST_REG_DATETIME", lastRegDatetime.isEmpty() ? null : lastRegDatetime);
            in_parmaters.put("V_LAST_ICODE", lastIcode.isEmpty() ? null : lastIcode);
            in_parmaters.put("V_LIMIT", limit);

            List<ProductItemDto>  items;
            if(isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))){
                items = b2BMallMapper.findHFoodAndMedicalWinnerKeyset(in_parmaters);
            }else{
                items = b2BMallMapper.findWinnerKeyset(in_parmaters);
            }

            boolean hasNext = false;

            if (items.size() > limit) {
                hasNext = true;
                items = items.subList(0, limit);
            }

            String nextRegDatetime = null;
            String nextIcode = null;

            if (!items.isEmpty()) {
                ProductItemDto last = items.get(items.size() - 1);
                nextRegDatetime = last.getReg_datetime();
                nextIcode = last.getIcode();
            }

            if(items==null ||  items.size() == 0){
                items = new ArrayList<>();
                items.add(new ProductItemDto());
                return   ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            }else {
                return   ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .hasNext(hasNext)
                        .next_reg_datetime(nextRegDatetime)
                        .next_icode(nextIcode)
                        .build();
            }

        }catch (Exception ex){
            return   ProductResultDto.builder()
                    .message(ex.getMessage()).build();

        }
    }

    public boolean isHFoodAndMedical(String dome) {
        Set<String> domeSet = new HashSet<>();
        domeSet.add("SHOPPRODINFO_OWNERCLAN");
        return domeSet.contains(dome.toUpperCase());
    }

    @PostMapping("updatefind")
    public ProductResultDto updatefind(@RequestBody @Valid Map<String, Object> parmaters) {
        return executeProductUpdate(() -> {
            //update
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));


            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0;
            if (page == 1) {
                totalcount = b2BMallMapper.updatecount(in_parmaters);
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount) / 1000);

            }

            List<ProductItemDto> items = new ArrayList<>();
            if(isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                items = b2BMallMapper.updatefindHFoodAndMedical(in_parmaters);
            }else{
                items = b2BMallMapper.updatefind(in_parmaters);
            }
//            List<ProductItemDto> items = b2BMallMapper.updatefind(in_parmaters);

            if (items == null || items.size() == 0) {
                items = new ArrayList<>();
                items.add(new ProductItemDto());
                return ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .build();
            } else {
                return ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .build();
            }
        });
    }

    @PostMapping("updatefind_keyset")
    public ProductResultDto updatefind_keyset(@RequestBody @Valid Map<String, Object> parmaters) {
        return executeProductUpdate(() -> {
            //update
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));

            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0;
            int limit = 1000;

            if (page == 1) {
                totalcount = b2BMallMapper.updatecount(in_parmaters);
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount) / 1000);
            }

            String lastUpDatetime = isNullString(parmaters.get("V_LAST_UP_DATETIME"));
            String lastIcode = isNullString(parmaters.get("V_LAST_ICODE"));
            in_parmaters.put("V_LAST_UP_DATETIME", lastUpDatetime.isEmpty() ? null : lastUpDatetime);
            in_parmaters.put("V_LAST_ICODE", lastIcode.isEmpty() ? null : lastIcode);
            in_parmaters.put("V_LIMIT", limit);

            List<ProductItemDto> items = new ArrayList<>();
            if (isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                items = b2BMallMapper.updatefindHFoodAndMedical_keyset(in_parmaters);
            } else {
                items = b2BMallMapper.updatefind_keyset(in_parmaters);
            }

            boolean hasNext = false;

            if (items.size() > limit) {
                hasNext = true;
                items = items.subList(0, limit);
            }

            String nextUpDatetime = null;
            String nextIcode = null;

            if (!items.isEmpty()) {
                ProductItemDto last = items.get(items.size() - 1);
                nextUpDatetime = last.getUp_datetime();
                nextIcode = last.getIcode();
            }

//            List<ProductItemDto> items = b2BMallMapper.updatefind(in_parmaters);

            if (items == null || items.size() == 0) {
                items = new ArrayList<>();
                items.add(new ProductItemDto());
                return ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .hasNext(hasNext)
                        .next_up_datetime(nextUpDatetime)
                        .next_icode(nextIcode)
                        .build();
            } else {
                return ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .hasNext(hasNext)
                        .next_up_datetime(nextUpDatetime)
                        .next_icode(nextIcode)
                        .build();
            }
        });
    }

    @GetMapping("updatefind_keyset_get")
    public ProductResultDto updatefind_keyset_get(@RequestParam Map<String, Object> parmaters,
                                                  HttpServletResponse response) {
        return executeProductUpdate(() -> {
            HttpCacheControl.setDefault(response);
            
            HashMap<String, Object> in_parmaters = new HashMap<>();
            in_parmaters.put("V_DOME", isNullString(parmaters.get("V_DOME")));
            in_parmaters.put("V_SDATE", isNullString(parmaters.get("V_SDATE")));
            in_parmaters.put("V_EDATE", isNullString(parmaters.get("V_EDATE")));
            in_parmaters.put("V_PAGE", isNullIntParse(parmaters.get("V_PAGE")));

            int page = isNullIntParse(parmaters.get("V_PAGE"));
            int togalpage = 0;
            double totalcount = 0;
            int count = 0;
            int limit = 1000;

            if (page == 1) {
                totalcount = b2BMallMapper.updatecount(in_parmaters);
                count = (int) totalcount;
                togalpage = (int) Math.ceil((totalcount) / 1000);
            }

            String lastUpDatetime = isNullString(parmaters.get("V_LAST_UP_DATETIME"));
            String lastIcode = isNullString(parmaters.get("V_LAST_ICODE"));
            in_parmaters.put("V_LAST_UP_DATETIME", lastUpDatetime.isEmpty() ? null : lastUpDatetime);
            in_parmaters.put("V_LAST_ICODE", lastIcode.isEmpty() ? null : lastIcode);
            in_parmaters.put("V_LIMIT", limit);

            List<ProductItemDto> items = new ArrayList<>();
            if (isHFoodAndMedical(isNullString(parmaters.get("V_DOME")))) {
                items = b2BMallMapper.updatefindHFoodAndMedical_keyset(in_parmaters);
            } else {
                items = b2BMallMapper.updatefind_keyset(in_parmaters);
            }

            boolean hasNext = false;

            if (items.size() > limit) {
                hasNext = true;
                items = items.subList(0, limit);
            }

            String nextUpDatetime = null;
            String nextIcode = null;

            if (!items.isEmpty()) {
                ProductItemDto last = items.get(items.size() - 1);
                nextUpDatetime = last.getUp_datetime();
                nextIcode = last.getIcode();
            }

//            List<ProductItemDto> items = b2BMallMapper.updatefind(in_parmaters);

            if (items == null || items.size() == 0) {
                items = new ArrayList<>();
                items.add(new ProductItemDto());
                return ProductResultDto.builder()
                        .total_count("0")
                        .total_page("0")
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("0")
                        .items(items)
                        .hasNext(hasNext)
                        .next_up_datetime(nextUpDatetime)
                        .next_icode(nextIcode)
                        .build();
            } else {
                return ProductResultDto.builder()
                        .total_count(isNullString(count))
                        .total_page(isNullString(togalpage))
                        .current_page(isNullString(in_parmaters.get("V_PAGE")))
                        .message("1")
                        .items(items)
                        .hasNext(hasNext)
                        .next_up_datetime(nextUpDatetime)
                        .next_icode(nextIcode)
                        .build();
            }
        });
    }

    @PostMapping("winner_info")
    public WinnerResultDto winner_info(@RequestBody @Valid Map<String, Object> parmaters) {
        try {
            return winnerService.getWinnerInfoPost(parmaters);
        } catch (Exception ex) {
            return WinnerResultDto.builder()
                                  .message(ex.getMessage())
                                  .build();
        }
    }

    @GetMapping("winner_info_get")
    public WinnerResultDto winner_info_get(@RequestParam Map<String, Object> parmaters,
                                           HttpServletResponse response) {
        try {
            return winnerService.getWinnerInfoGet(parmaters, response);
        } catch (Exception ex) {
            return WinnerResultDto.builder()
                                  .message(ex.getMessage())
                                  .build();
        }
    }

    @GetMapping("winner_info_get_v3")
    public WinnerResultDto winner_info_get_v3(@RequestParam Map<String, Object> parmaters,
                                           HttpServletResponse response) {
        try {
            return winnerService.getWinnerInfoGet_v3(parmaters, response);
        } catch (Exception ex) {
            return WinnerResultDto.builder()
                                  .message(ex.getMessage())
                                  .build();
        }
    }

    
    @PostMapping("winner_group_id")
    public WinnerResultDto winner_group_id(@RequestBody JsonNode body) {
        try {
            return winnerService.getWinnerGroupIdPost(body);

        } catch (Exception ex) {
            return WinnerResultDto.builder()
                    .message(ex.getMessage())
                    .build();
        }
    }

    
    @GetMapping("winner_group_id_get")
    public WinnerResultDto winner_group_id_get(@RequestParam Map<String, Object> parmaters,
                                           HttpServletResponse response) {
        try {
            return winnerService.getWinnerGroupIdGet(parmaters, response);

        } catch (Exception ex) {
            return WinnerResultDto.builder()
                    .message(ex.getMessage())
                    .build();
        }
    }

}
