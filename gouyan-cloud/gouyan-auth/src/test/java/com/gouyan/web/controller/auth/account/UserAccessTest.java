/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从本类可继续追踪 SysUserServiceImpl、SysUserController 的实现或映射。
 */
package com.gouyan.web.controller.auth.account;

import com.gouyan.common.utils.JwtUtil;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.service.impl.SysUserServiceImpl;
import com.gouyan.web.controller.auth.SysUserController;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.junit.jupiter.api.*;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserAccessTest {
    // users 保存users，SysUserServiceImpl 类型。在 setUp、regularAccountCannotReadAnotherAccount、selfUpdateCannotElevateRole、regularAccountCannotCreateOrDeleteOtherUsers 中使用。private 将访问限制在所属类内。
    private SysUserServiceImpl users;
    // controller 保存controller，SysUserController 类型。在 setUp、regularAccountCannotReadAnotherAccount、selfUpdateCannotElevateRole、regularAccountCannotCreateOrDeleteOtherUsers 中使用。private 将访问限制在所属类内。
    private SysUserController controller;
    // 设置Up。返回 void（无结果值）。
    // 每个测试方法执行前调用，准备测试数据；移除后测试需自行初始化。
    @BeforeEach
    void setUp() {
        users = mock(SysUserServiceImpl.class); controller = new SysUserController();
        ReflectionTestUtils.setField(controller, "sysUserService", users);
    }
    // cleanUp。返回 void（无结果值）。
    // 每个测试方法执行后调用，清理测试产生的状态；移除后此清理不会自动执行。
    @AfterEach
    void cleanUp() { ThreadContext.unbindSubject(); }

    // regularAccountCannotReadAnotherAccount。方法中调用 controller.findById。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void regularAccountCannotReadAnotherAccount() {
        signIn(3L);
        assertThrows(AuthenticationException.class, () -> controller.findById(99L));
        verify(users, never()).findById(any());
    }
    // selfUpdateCannotElevateRole。方法中调用 update.setUserId、update.setRoleId、users.update、controller.update、update.getRoleId。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void selfUpdateCannotElevateRole() {
        signIn(3L);
        SysUser update = new SysUser(); update.setUserId(42L); update.setRoleId(1L);
        when(users.update(any(SysUser.class))).thenReturn(1);
        controller.update(update);
        assertEquals(3L, update.getRoleId());
    }
    // regularAccountCannotCreateOrDeleteOtherUsers。方法中调用 controller.add、controller.delete。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void regularAccountCannotCreateOrDeleteOtherUsers() {
        signIn(3L);
        assertThrows(AuthenticationException.class, () -> controller.add(new SysUser()));
        assertThrows(AuthenticationException.class, () -> controller.delete(new Long[]{99L}));
        verify(users, never()).add(any()); verify(users, never()).delete(any());
    }
    // administratorCanStillCreateUsers。方法中调用 users.add、controller.add。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void administratorCanStillCreateUsers() {
        signIn(1L);
        when(users.add(any(SysUser.class))).thenReturn(1);
        assertEquals(200, controller.add(new SysUser()).get("code"));
    }
    // signIn。方法中调用 actor.setUserId、actor.setRoleId、users.findByName、subject.getPrincipal。参数 role（角色，Long）。返回 void（无结果值）。
    private void signIn(Long role) {
        SysUser actor = new SysUser(); actor.setUserId(42L); actor.setRoleId(role);
        when(users.findByName("test-user")).thenReturn(actor);
        Subject subject = mock(Subject.class); when(subject.getPrincipal()).thenReturn(JwtUtil.sign("test-user"));
        ThreadContext.bind(subject);
    }
}
