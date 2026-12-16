/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从本类可继续追踪 SysUserMapper、SysUserServiceImpl 的实现或映射。
 */
package com.gouyan.web.controller.auth.account;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.mapper.SysUserMapper;
import com.gouyan.system.service.impl.SysUserServiceImpl;
import org.apache.shiro.authc.AuthenticationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.*;
import java.util.concurrent.*;
import java.util.regex.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    // mapper 保存数据映射器，SysUserMapper 类型。在 setUp、missingMailConfigurationDoesNotPretendToSend、resetUsesBoundUserAndBcryptAndCodeCannotBeReplayed、fiveIncorrectAttemptsInvalidateEvenTheCorrectCode 中使用。private 将访问限制在所属类内。
    private SysUserMapper mapper;
    // users 保存users，SysUserServiceImpl 类型。在 setUp、publicRegistrationAssignsOnlyRegularRoleAndUsesVerifiedCaptcha、registrationCannotBypassCaptcha、missingMailConfigurationDoesNotPretendToSend 中使用。private 将访问限制在所属类内。
    private SysUserServiceImpl users;
    // captcha 保存图形验证码，CaptchaService 类型。在 setUp、publicRegistrationAssignsOnlyRegularRoleAndUsesVerifiedCaptcha、invalidCaptchaCannotSendEmail、missingMailConfigurationDoesNotPretendToSend 中使用。private 将访问限制在所属类内。
    private CaptchaService captcha;
    // mail 保存mail，JavaMailSender 类型。在 setUp、invalidCaptchaCannotSendEmail、missingMailConfigurationDoesNotPretendToSend、nonexistentAccountAndWrongEmailDoNotSendMessages 中使用。private 将访问限制在所属类内。
    private JavaMailSender mail;
    // service 保存业务服务，AccountService 类型。在 setUp、publicRegistrationAssignsOnlyRegularRoleAndUsesVerifiedCaptcha、invalidCaptchaCannotSendEmail、registrationCannotBypassCaptcha 中使用。private 将访问限制在所属类内。
    private AccountService service;
    // clock 保存时间来源，MutableClock 类型。在 setUp、missingMailConfigurationDoesNotPretendToSend、expiredCodeCannotChangePassword、resendHasCooldownAndReplacesPreviousCode 中使用。private 将访问限制在所属类内。
    private MutableClock clock;

    // 设置Up。方法中调用 captcha.verification、user.setUserId、user.setUserName、user.setEmail、mapper.findByName。返回 void（无结果值）。
    // 每个测试方法执行前调用，准备测试数据；移除后测试需自行初始化。
    @BeforeEach
    void setUp() {
        mapper = mock(SysUserMapper.class);
        users = mock(SysUserServiceImpl.class);
        captcha = mock(CaptchaService.class);
        mail = mock(JavaMailSender.class);
        clock = new MutableClock();
        service = new AccountService(mapper, users, captcha, mail, true, "sender@example.invalid", clock);
        when(captcha.verification(any(CaptchaVO.class))).thenReturn(ResponseModel.success());
        SysUser user = new SysUser();
        user.setUserId(42L); user.setUserName("test-user"); user.setEmail("owner@example.invalid");
        when(mapper.findByName("test-user")).thenReturn(user);
        when(mapper.resetPassword(eq(42L), anyString(), eq("owner@example.invalid"))).thenReturn(1);
    }

    // publicRegistrationAssignsOnlyRegularRoleAndUsesVerifiedCaptcha。方法中调用 request.setUserName、request.setEmail、request.setPassword、request.setConfirmPassword、request.setSex。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void publicRegistrationAssignsOnlyRegularRoleAndUsesVerifiedCaptcha() {
        AccountRequests.Register request = new AccountRequests.Register();
        request.setUserName("new-user"); request.setEmail("new@example.invalid");
        request.setPassword("new-secret"); request.setConfirmPassword("new-secret");
        request.setSex(false); request.setCaptchaVerification("proof");
        when(users.add(any(SysUser.class))).thenReturn(1);
        service.register(request, "client");
        ArgumentCaptor<SysUser> saved = ArgumentCaptor.forClass(SysUser.class);
        verify(users).add(saved.capture());
        assertEquals(3L, saved.getValue().getRoleId());
        assertNull(saved.getValue().getUserId());
        assertEquals("[]", saved.getValue().getUserPicture());
        ArgumentCaptor<CaptchaVO> checked = ArgumentCaptor.forClass(CaptchaVO.class);
        verify(captcha).verification(checked.capture());
        assertEquals("proof", checked.getValue().getCaptchaVerification());
    }

    // invalidCaptchaCannotSendEmail。方法中调用 captcha.verification、service.sendCode。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void invalidCaptchaCannotSendEmail() {
        when(captcha.verification(any(CaptchaVO.class))).thenReturn(ResponseModel.errorMsg("invalid"));
        assertThrows(AuthenticationException.class, () -> service.sendCode(send(), "client"));
        verify(mail, never()).send(any(SimpleMailMessage.class));
    }

    // registrationCannotBypassCaptcha。方法中调用 request.setPassword、request.setConfirmPassword、service.register。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void registrationCannotBypassCaptcha() {
        AccountRequests.Register request = new AccountRequests.Register();
        request.setPassword("new-secret"); request.setConfirmPassword("new-secret");
        assertThrows(AuthenticationException.class, () -> service.register(request, "client"));
        verify(users, never()).add(any());
    }

    // missingMailConfigurationDoesNotPretendToSend。方法中调用 service.sendCode。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void missingMailConfigurationDoesNotPretendToSend() {
        service = new AccountService(mapper, users, captcha, mail, false, "", clock);
        assertTrue(assertThrows(AuthenticationException.class, () -> service.sendCode(send(), "client"))
                .getMessage().contains("尚未配置"));
        verify(mail, never()).send(any(SimpleMailMessage.class));
    }

    // nonexistentAccountAndWrongEmailDoNotSendMessages。方法中调用 request.setEmail、service.sendCode、request.setUserName。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void nonexistentAccountAndWrongEmailDoNotSendMessages() {
        AccountRequests.SendCode request = send(); request.setEmail("attacker@example.invalid");
        service.sendCode(request, "client");
        request.setUserName("missing-user"); service.sendCode(request, "client");
        verify(mail, never()).send(any(SimpleMailMessage.class));
    }

    // resetUsesBoundUserAndBcryptAndCodeCannotBeReplayed。方法中调用 service.reset、hash.capture、hash.getValue。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void resetUsesBoundUserAndBcryptAndCodeCannotBeReplayed() {
        String code = issue();
        service.reset(reset(code), "client");
        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(mapper).resetPassword(eq(42L), hash.capture(), eq("owner@example.invalid"));
        assertTrue(new BCryptPasswordEncoder().matches("new-secret", hash.getValue()));
        assertThrows(AuthenticationException.class, () -> service.reset(reset(code), "client"));
        verify(mapper, times(1)).resetPassword(anyLong(), anyString(), anyString());
    }

    // fiveIncorrectAttemptsInvalidateEvenTheCorrectCode。方法中调用 service.reset。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void fiveIncorrectAttemptsInvalidateEvenTheCorrectCode() {
        String code = issue();
        String wrong = "000000".equals(code) ? "111111" : "000000";
        // 每轮先检查 i < 5，条件成立时执行循环体，条件为假时退出。
        for (int i = 0; i < 5; i++) {
            assertThrows(AuthenticationException.class, () -> service.reset(reset(wrong), "client"));
        }
        assertThrows(AuthenticationException.class, () -> service.reset(reset(code), "client"));
        verify(mapper, never()).resetPassword(anyLong(), anyString(), anyString());
    }

    // codeIsBoundToBothAccountAndEmail。方法中调用 wrong.setEmail、service.reset、wrong.setUserName。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void codeIsBoundToBothAccountAndEmail() {
        String code = issue();
        AccountRequests.Reset wrong = reset(code); wrong.setEmail("other@example.invalid");
        assertThrows(AuthenticationException.class, () -> service.reset(wrong, "client"));
        wrong.setEmail("owner@example.invalid"); wrong.setUserName("other-user");
        assertThrows(AuthenticationException.class, () -> service.reset(wrong, "client"));
        verify(mapper, never()).resetPassword(anyLong(), anyString(), anyString());
    }

    // expiredCodeCannotChangePassword。方法中调用 clock.advance、service.reset。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void expiredCodeCannotChangePassword() {
        String code = issue(); clock.advance(600000);
        assertThrows(AuthenticationException.class, () -> service.reset(reset(code), "client"));
        verify(mapper, never()).resetPassword(anyLong(), anyString(), anyString());
    }

    // resendHasCooldownAndReplacesPreviousCode。方法中调用 service.sendCode、clock.advance、first.equals、service.reset。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void resendHasCooldownAndReplacesPreviousCode() {
        String first = issue();
        assertThrows(AuthenticationException.class, () -> service.sendCode(send(), "client"));
        clock.advance(60000);
        String second = issue();
        if (!first.equals(second)) assertThrows(AuthenticationException.class, () -> service.reset(reset(first), "client"));
        service.reset(reset(second), "client");
    }

    // smtpFailureDoesNotActivateUnsentChallenge。方法中调用 service.sendCode、sent.capture、service.reset、sent.getValue。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void smtpFailureDoesNotActivateUnsentChallenge() {
        doThrow(new MailSendException("offline")).when(mail).send(any(SimpleMailMessage.class));
        assertThrows(AuthenticationException.class, () -> service.sendCode(send(), "client"));
        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(sent.capture());
        assertThrows(AuthenticationException.class, () -> service.reset(reset(extractCode(sent.getValue())), "client"));
        verify(mapper, never()).resetPassword(anyLong(), anyString(), anyString());
    }

    // concurrentRedemptionChangesPasswordExactlyOnce。方法中调用 start.await、service.reset、executor.submit、start.countDown、a.get。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void concurrentRedemptionChangesPasswordExactlyOnce() throws Exception {
        String code = issue(); ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Boolean> redeem = () -> { start.await(); try { service.reset(reset(code), "client"); return true; }
            // 捕获 try 中抛出的 AuthenticationException，进入下方的异常处理分支。
            catch (AuthenticationException expected) { return false; } };
        try {
            Future<Boolean> a = executor.submit(redeem), b = executor.submit(redeem); start.countDown();
            assertNotEquals(a.get(5, TimeUnit.SECONDS), b.get(5, TimeUnit.SECONDS));
            verify(mapper, times(1)).resetPassword(anyLong(), anyString(), anyString());
        } finally { executor.shutdownNow(); }
    }

    // repeatedRequestsFromOneAddressAreLimitedEvenForUnknownAccounts。方法中调用 request.setUserName、service.sendCode。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void repeatedRequestsFromOneAddressAreLimitedEvenForUnknownAccounts() {
        // 每轮先检查 i < 20，条件成立时执行循环体，条件为假时退出。
        for (int i = 0; i < 20; i++) {
            AccountRequests.SendCode request = send(); request.setUserName("missing-" + i);
            service.sendCode(request, "client");
        }
        AccountRequests.SendCode request = send(); request.setUserName("missing-21");
        assertThrows(AuthenticationException.class, () -> service.sendCode(request, "client"));
        verify(mail, never()).send(any(SimpleMailMessage.class));
    }

    // issue。方法中调用 service.sendCode、sent.capture、sent.getAllValues、message.getTo。返回 String。
    private String issue() {
        service.sendCode(send(), "client");
        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, atLeastOnce()).send(sent.capture());
        SimpleMailMessage message = sent.getAllValues().get(sent.getAllValues().size() - 1);
        assertArrayEquals(new String[]{"owner@example.invalid"}, message.getTo());
        return extractCode(message);
    }
    // extractCode。方法中调用 message.getText、matcher.find、matcher.group。参数 message（message，SimpleMailMessage）。返回 String。
    private String extractCode(SimpleMailMessage message) {
        Matcher matcher = Pattern.compile("验证码：(\\d{6})").matcher(message.getText());
        assertTrue(matcher.find()); return matcher.group(1);
    }
    // send。方法中调用 request.setUserName、request.setEmail、request.setCaptchaVerification。返回 AccountRequests.SendCode。
    private AccountRequests.SendCode send() {
        AccountRequests.SendCode request = new AccountRequests.SendCode();
        request.setUserName("test-user"); request.setEmail("owner@example.invalid"); request.setCaptchaVerification("proof");
        return request;
    }
    // 重置密码。方法中调用 request.setUserName、request.setEmail、request.setCode、request.setPassword、request.setConfirmPassword。参数 code（验证码，String）。返回 AccountRequests.Reset。
    private AccountRequests.Reset reset(String code) {
        AccountRequests.Reset request = new AccountRequests.Reset();
        request.setUserName("test-user"); request.setEmail("owner@example.invalid"); request.setCode(code);
        request.setPassword("new-secret"); request.setConfirmPassword("new-secret"); return request;
    }
    // private 将访问限制在所属类内，static 表示由类持有或调用。继承 Clock，可复用父类成员。
    private static class MutableClock extends Clock {
        // now 保存当前时间，long 基本整数类型，适合较大数值。在 advance、instant、millis 中使用。。
        long now = 1000000;
        // advance。参数 ms（ms，long）。返回 void（无结果值）。
        void advance(long ms) { now += ms; }
        // 访问Zone。返回 ZoneId。
        public ZoneId getZone() { return ZoneOffset.UTC; }
        // withZone。参数 zone（zone，ZoneId）。返回 Clock。
        public Clock withZone(ZoneId zone) { return this; }
        // instant。返回 Instant。
        public Instant instant() { return Instant.ofEpochMilli(now); }
        // millis。返回 long。
        public long millis() { return now; }
    }
}
