/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从本类可继续追踪 SysUserMapper、SysUserServiceImpl、SysUserController 的实现或映射。
 */
package com.gouyan.web.controller.auth.account;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gouyan.common.utils.JwtUtil;
import com.gouyan.framework.exception.GlobalExceptionHandler;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.mapper.SysUserMapper;
import com.gouyan.system.service.impl.SysUserServiceImpl;
import com.gouyan.web.controller.auth.SysUserController;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.junit.jupiter.api.*;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserProfileUpdateTest {
    // cleanUp。返回 void（无结果值）。
    // 每个测试方法执行后调用，清理测试产生的状态；移除后此清理不会自动执行。
    @AfterEach
    void cleanUp() { ThreadContext.unbindSubject(); }

    // profileWithoutPasswordPreservesLegacyHashAndSalt。方法中调用 origin.setPassword、origin.setSalt、update.getPassword、update.getSalt、origin.getSex。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void profileWithoutPasswordPreservesLegacyHashAndSalt() {
        SysUser origin = origin(); origin.setPassword("legacy-hash"); origin.setSalt("legacy-salt");
        SysUser update = update();
        service(origin).update(update);
        assertEquals("legacy-hash", update.getPassword());
        assertEquals("legacy-salt", update.getSalt());
        assertEquals(origin.getSex(), update.getSex());
    }

    // blankEditPasswordPreservesExistingBcryptHash。方法中调用 origin.setPassword、update.setPassword、origin.getPassword、update.getPassword、update.getSalt。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void blankEditPasswordPreservesExistingBcryptHash() {
        SysUser origin = origin(); origin.setPassword(new BCryptPasswordEncoder().encode("old-secret"));
        SysUser update = update(); update.setPassword("");
        service(origin).update(update);
        assertEquals(origin.getPassword(), update.getPassword());
        assertNull(update.getSalt());
    }

    // explicitNewPasswordIsBcryptEncodedAndLegacySaltRemoved。方法中调用 origin.setPassword、origin.setSalt、update.setPassword、update.getPassword、update.getSalt。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void explicitNewPasswordIsBcryptEncodedAndLegacySaltRemoved() {
        SysUser origin = origin(); origin.setPassword("legacy-hash"); origin.setSalt("old-salt");
        SysUser update = update(); update.setPassword("new-secret");
        service(origin).update(update);
        assertTrue(new BCryptPasswordEncoder().matches("new-secret", update.getPassword()));
        assertNull(update.getSalt());
    }

    // putWithoutPasswordPassesValidationAndDoesNotReturnCredentials。方法中调用 users.update、mvc.perform。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void putWithoutPasswordPassesValidationAndDoesNotReturnCredentials() throws Exception {
        SysUserServiceImpl users = mock(SysUserServiceImpl.class);
        MockMvc mvc = mvc(users);
        when(users.update(any(SysUser.class))).thenReturn(1);
        mvc.perform(put("/sysUser").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":42,\"userName\":\"old-user\",\"email\":\"\",\"phoneNumber\":\"\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.salt").doesNotExist());
        verify(users).update(any(SysUser.class));
    }

    // postStillRequiresPasswordAndPutRejectsShortNonblankPassword。方法中调用 mvc.perform。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void postStillRequiresPasswordAndPutRejectsShortNonblankPassword() throws Exception {
        SysUserServiceImpl users = mock(SysUserServiceImpl.class);
        MockMvc mvc = mvc(users);
        mvc.perform(post("/sysUser").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userName\":\"new-user\"}"))
                .andExpect(jsonPath("$.code").value(500));
        mvc.perform(put("/sysUser").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":42,\"userName\":\"old-user\",\"password\":\"bad\"}"))
                .andExpect(jsonPath("$.code").value(500));
        verify(users, never()).add(any()); verify(users, never()).update(any());
    }

    // selfRenameReturnsTokenForNewLoginName。方法中调用 users.update、mvc.perform。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void selfRenameReturnsTokenForNewLoginName() throws Exception {
        SysUserServiceImpl users = mock(SysUserServiceImpl.class);
        MockMvc mvc = mvc(users); when(users.update(any())).thenReturn(1);
        String body = mvc.perform(put("/sysUser").contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":42,\"userName\":\"new-user\"}"))
                .andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.token").isString())
                .andReturn().getResponse().getContentAsString();
        String token = new ObjectMapper().readTree(body).get("data").get("token").asText();
        assertEquals("new-user", JwtUtil.getUsername(token));
        assertTrue(JwtUtil.verify(token, "new-user"));
    }

    // mvc。方法中调用 subject.getPrincipal、actor.setRoleId、users.findByName。参数 users（users，SysUserServiceImpl）。返回 MockMvc。
    private MockMvc mvc(SysUserServiceImpl users) {
        Subject subject = mock(Subject.class);
        when(subject.getPrincipal()).thenReturn(JwtUtil.sign("old-user")); ThreadContext.bind(subject);
        SysUser actor = origin(); actor.setRoleId(1L);
        when(users.findByName("old-user")).thenReturn(actor);
        SysUserController controller = new SysUserController();
        ReflectionTestUtils.setField(controller, "sysUserService", users);
        return MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
    }
    // service。方法中调用 mapper.findById、mapper.findUsersByName、mapper.update。参数 origin（origin，SysUser）。返回 SysUserServiceImpl。
    private SysUserServiceImpl service(SysUser origin) {
        SysUserMapper mapper = mock(SysUserMapper.class);
        when(mapper.findById(42L)).thenReturn(origin);
        when(mapper.findUsersByName(anyString())).thenReturn(Collections.singletonList(42L));
        when(mapper.update(any())).thenReturn(1);
        SysUserServiceImpl service = new SysUserServiceImpl(); ReflectionTestUtils.setField(service, "sysUserMapper", mapper);
        return service;
    }
    // origin。方法中调用 user.setUserId、user.setUserName、user.setSex。返回 SysUser。
    private SysUser origin() {
        SysUser user = new SysUser(); user.setUserId(42L); user.setUserName("old-user"); user.setSex(true); return user;
    }
    // 更新已有记录。方法中调用 user.setUserId、user.setUserName。返回 SysUser。
    private SysUser update() {
        SysUser user = new SysUser(); user.setUserId(42L); user.setUserName("old-user"); return user;
    }
}
