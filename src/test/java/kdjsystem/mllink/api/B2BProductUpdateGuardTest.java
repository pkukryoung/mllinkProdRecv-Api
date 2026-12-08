package kdjsystem.mllink.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import kdjsystem.mllink.dto.b2bmall.ProductItemDto;
import kdjsystem.mllink.dto.b2bmall.WinnerResultDto;
import kdjsystem.mllink.exception.CustomResponseEntityExceptionHandler;
import kdjsystem.mllink.mapper.B2BMallMapper;
import kdjsystem.mllink.service.WinnerService;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.sql.SQLException;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class B2BProductUpdateGuardTest {
    private static final String PATH = "/api/v1/b2bmall/";
    private static final String CACHE = "/api/cache/v1/b2bmall/";
    private static final String BODY = "{\"V_DOME\":\"SHOPPRODINFO_DOMEME\",\"V_PAGE\":1}";
    private B2BMallMapper mapper;
    private WinnerService winner;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mapper = mock(B2BMallMapper.class);
        winner = mock(WinnerService.class);
        B2BMallController controller = new B2BMallController(mapper, new ObjectMapper(), winner);
        mvc = MockMvcBuilders.standaloneSetup(controller, new B2BMallCacheProxyController(controller))
                .setControllerAdvice(new CustomResponseEntityExceptionHandler())
                .build();
        when(mapper.updatefind_keyset(anyMap())).thenReturn(Collections.emptyList());
    }

    @Test
    void timeoutIsAppliedOnlyToCountMapper() {
        Configuration config = new Configuration();
        config.addMapper(B2BMallMapper.class);
        String id = B2BMallMapper.class.getName() + ".";
        assertEquals(25, config.getMappedStatement(id + "updatecount").getTimeout());
        assertNull(config.getMappedStatement(id + "updatefind_keyset").getTimeout());
        assertNull(config.getMappedStatement(id + "updatefind").getTimeout());
    }

    @Test
    void concurrentRequestsShareGuardAndWinnerCanStillRun() throws Exception {
        CountDownLatch insideCount = new CountDownLatch(1);
        CountDownLatch unblock = new CountDownLatch(1);
        when(mapper.updatecount(anyMap())).thenAnswer(request -> {
            insideCount.countDown();
            assertTrue(unblock.await(8, TimeUnit.SECONDS));
            return 0;
        });
        when(winner.getWinnerInfoGet_v3(anyMap(), any())).thenReturn(WinnerResultDto.builder().build());
        CompletableFuture<Integer> first = CompletableFuture.supplyAsync(() -> {
            try {
                return mvc.perform(get(PATH + "updatefind_keyset_get")
                        .param("V_DOME", "SHOPPRODINFO_DOMEME").param("V_PAGE", "1"))
                        .andReturn().getResponse().getStatus();
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        });
        try {
            assertTrue(insideCount.await(4, TimeUnit.SECONDS));
            mvc.perform(post(PATH + "updatefind").contentType("application/json").content(BODY))
                    .andExpect(status().isServiceUnavailable());
            mvc.perform(post(CACHE + "updatefind_keyset").contentType("application/json").content(BODY))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(header().string("Retry-After", "30"))
                    .andExpect(header().string("Cache-Control", "no-store"));
            mvc.perform(get(CACHE + "updatefind_keyset_get").param("V_PAGE", "1"))
                    .andExpect(status().isServiceUnavailable());
            mvc.perform(get(PATH + "winner_info_get_v3")).andExpect(status().isOk());
            verify(mapper, times(1)).updatecount(anyMap());
        } finally {
            unblock.countDown();
        }
        assertEquals(200, first.get(4, TimeUnit.SECONDS));
    }

    @Test
    void countCancellationReturnsRetryAfterAndPermitIsReusable() throws Exception {
        when(mapper.updatecount(anyMap()))
                .thenThrow(new PersistenceException(new SQLException("internal payload", "57014")))
                .thenReturn(0);
        mvc.perform(get(CACHE + "updatefind_keyset_get").param("V_DOME", "SHOPPRODINFO_DOMEME")
                        .param("V_PAGE", "1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "30"))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().string(not(containsString("internal payload"))));
        verify(mapper, never()).updatefind_keyset(anyMap());
        mvc.perform(get(PATH + "updatefind_keyset_get").param("V_DOME", "SHOPPRODINFO_DOMEME")
                        .param("V_PAGE", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total_count").value("0"));
        verify(mapper, times(2)).updatecount(anyMap());
    }

    @Test
    void legacyReceivesFreshExactCountAndKeysetCursor() throws Exception {
        ProductItemDto item = new ProductItemDto();
        item.setIcode("SAMPLE");
        item.setUp_datetime("2026-11-27 00:00:00");
        when(mapper.updatecount(anyMap())).thenReturn(1, 1001);
        when(mapper.updatefind_keyset(anyMap())).thenReturn(
                Collections.singletonList(item), Collections.nCopies(1001, item));
        mvc.perform(get(PATH + "updatefind_keyset_get").param("V_DOME", "SHOPPRODINFO_DOMEME")
                        .param("V_PAGE", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_count").value("1"))
                .andExpect(jsonPath("$.total_page").value("1"))
                .andExpect(jsonPath("$.hasNext").value(false));
        mvc.perform(get(PATH + "updatefind_keyset_get").param("V_DOME", "SHOPPRODINFO_DOMEME")
                        .param("V_PAGE", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1000))
                .andExpect(jsonPath("$.total_count").value("1001"))
                .andExpect(jsonPath("$.total_page").value("2"))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.next_icode").value("SAMPLE"));
    }
}
