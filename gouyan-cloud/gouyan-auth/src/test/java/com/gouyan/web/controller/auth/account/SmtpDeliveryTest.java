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
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Properties;
import java.util.concurrent.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Real SMTP transport into a loopback-only disposable mailbox, never an external address. */
class SmtpDeliveryTest {
    // utf8EmailDeliveredOverSmtpCanBeUsedToResetPassword。方法中调用 server.setSoTimeout、executor.submit、sender.setHost、sender.setPort、server.getLocalPort。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void utf8EmailDeliveredOverSmtpCanBeUsedToResetPassword() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            server.setSoTimeout(10000);
            Future<String> received = executor.submit(() -> receive(server));
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost("127.0.0.1"); sender.setPort(server.getLocalPort()); sender.setDefaultEncoding("UTF-8");
            sender.getJavaMailProperties().setProperty("mail.smtp.connectiontimeout", "3000");
            sender.getJavaMailProperties().setProperty("mail.smtp.timeout", "3000");
            SysUserMapper mapper = mock(SysUserMapper.class);
            SysUser user = new SysUser(); user.setUserId(42L); user.setEmail("owner@example.invalid");
            when(mapper.findByName("test-user")).thenReturn(user);
            when(mapper.resetPassword(eq(42L), anyString(), eq(user.getEmail()))).thenReturn(1);
            CaptchaService captcha = mock(CaptchaService.class);
            when(captcha.verification(any(CaptchaVO.class))).thenReturn(ResponseModel.success());
            AccountService service = new AccountService(mapper, mock(SysUserServiceImpl.class), captcha,
                    sender, true, "sender@example.invalid", Clock.systemUTC());
            AccountRequests.SendCode request = new AccountRequests.SendCode(); request.setUserName("test-user");
            request.setEmail(user.getEmail()); request.setCaptchaVerification("test-proof");
            service.sendCode(request, "local-test");
            MimeMessage email = new MimeMessage(Session.getInstance(new Properties()),
                    new ByteArrayInputStream(received.get(10, TimeUnit.SECONDS).getBytes(StandardCharsets.US_ASCII)));
            assertEquals("狗眼电影 - 找回密码验证码", email.getSubject());
            String body = email.getContent().toString();
            Matcher matcher = Pattern.compile("验证码：(\\d{6})").matcher(body);
            assertTrue(matcher.find());
            AccountRequests.Reset reset = new AccountRequests.Reset(); reset.setUserName("test-user");
            reset.setEmail(user.getEmail()); reset.setCode(matcher.group(1));
            reset.setPassword("new-secret"); reset.setConfirmPassword("new-secret");
            service.reset(reset, "local-test");
            verify(mapper).resetPassword(eq(42L), anyString(), eq(user.getEmail()));
        } finally { executor.shutdownNow(); }
    }

    // receive。方法中调用 server.accept、client.setSoTimeout、client.getInputStream、client.getOutputStream、output.print。参数 server（server，ServerSocket）。返回 String。
    private String receive(ServerSocket server) throws IOException {
        try (Socket client = server.accept()) {
            client.setSoTimeout(10000);
            BufferedReader input = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
            PrintWriter output = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.US_ASCII), true);
            output.print("220 localhost test SMTP\r\n"); output.flush();
            StringBuilder message = new StringBuilder();
            String line;
            // 每轮先检查 ((line = input.readLine()) != null)，条件成立时执行循环体，条件为假时退出。
            while ((line = input.readLine()) != null) {
                if (line.startsWith("DATA")) {
                    output.print("354 Send message\r\n"); output.flush();
                    // 每轮先检查 ((line = input.readLine()) != null && !line.equals("."))，条件成立时执行循环体，条件为假时退出。
                    while ((line = input.readLine()) != null && !line.equals(".")) message.append(line).append("\r\n");
                    output.print("250 Accepted\r\n");
                } else if (line.startsWith("QUIT")) {
                    output.print("221 Bye\r\n"); output.flush(); break;
                } else { output.print("250 OK\r\n"); }
                output.flush();
            }
            return message.toString();
        }
    }
}
