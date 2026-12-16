/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从测试方法的准备、执行和断言追踪被测逻辑。
 */
package com.gouyan.web.controller.auth.account;

import com.gouyan.framework.config.ShiroConfig;
import com.gouyan.framework.exception.GlobalExceptionHandler;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountControllerTest {
    // service 保存业务服务，AccountService 类型。在 setUp、missingCaptchaStopsRegistrationBeforeCallingService、invalidEmailAndMissingCodeCannotReachResetService 中使用。private 将访问限制在所属类内。
    private AccountService service;
    // mvc 保存mvc，MockMvc 类型。在 setUp、missingCaptchaStopsRegistrationBeforeCallingService、invalidEmailAndMissingCodeCannotReachResetService、sendResponseDoesNotExposeCodeOrAccountExistence 中使用。private 将访问限制在所属类内。
    private MockMvc mvc;
    // 设置Up。返回 void（无结果值）。
    // 每个测试方法执行前调用，准备测试数据；移除后测试需自行初始化。
    @BeforeEach
    void setUp() {
        service = mock(AccountService.class);
        mvc = MockMvcBuilders.standaloneSetup(new AccountController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    // missingCaptchaStopsRegistrationBeforeCallingService。方法中调用 mvc.perform。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void missingCaptchaStopsRegistrationBeforeCallingService() throws Exception {
        mvc.perform(post("/sysUser/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userName\":\"new-user\",\"email\":\"owner@example.invalid\",\"password\":\"new-secret\",\"confirmPassword\":\"new-secret\",\"sex\":false}"))
                .andExpect(jsonPath("$.code").value(500));
        verifyNoInteractions(service);
    }

    // invalidEmailAndMissingCodeCannotReachResetService。方法中调用 mvc.perform。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void invalidEmailAndMissingCodeCannotReachResetService() throws Exception {
        mvc.perform(post("/sysUser/password/reset").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userName\":\"new-user\",\"email\":\"not-an-email\",\"password\":\"new-secret\",\"confirmPassword\":\"new-secret\"}"))
                .andExpect(jsonPath("$.code").value(500));
        verifyNoInteractions(service);
    }

    // sendResponseDoesNotExposeCodeOrAccountExistence。方法中调用 mvc.perform。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void sendResponseDoesNotExposeCodeOrAccountExistence() throws Exception {
        mvc.perform(post("/sysUser/password/code").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userName\":\"new-user\",\"email\":\"owner@example.invalid\",\"captchaVerification\":\"proof\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    // onlyExplicitPublicAccountEndpointsBypassAuthentication。方法中调用 rules.get、rules.containsKey。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void onlyExplicitPublicAccountEndpointsBypassAuthentication() {
        Map<String, String> rules = new ShiroConfig()
                .getShiroFilterFactoryBean(new DefaultWebSecurityManager()).getFilterChainDefinitionMap();
        assertEquals("anon", rules.get("/sysUser/register"));
        assertEquals("anon", rules.get("/sysUser/password/code"));
        assertEquals("anon", rules.get("/sysUser/password/reset"));
        assertFalse(rules.containsKey("/sysUser/**"));
        assertEquals("jwt", rules.get("/**"));
    }
}
