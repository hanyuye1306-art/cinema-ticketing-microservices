/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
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
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Single-auth-instance, bounded, expiring challenges; codes never reach logs or API responses. */
// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。
public class AccountService {
    // TTL 保存TTL，long 基本整数类型，适合较大数值。在 sendCode、clean 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    // 时间差统一用毫秒。TTL 是验证码有效期和计数窗口，COOLDOWN 是重复发送间隔。
    private static final long TTL = 10 * 60 * 1000L;
    // COOLDOWN 保存COOLDOWN，long 基本整数类型，适合较大数值。在 sendCode 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long COOLDOWN = 60 * 1000L;
    // CAPACITY 保存CAPACITY，int 基本整数类型。在 ensureCapacity 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final int CAPACITY = 10000;
    // ENCODER 保存ENCODER，BCryptPasswordEncoder 类型。在 reset 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    // mapper 保存数据映射器，SysUserMapper 类型。在 sendCode、reset 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysUserMapper mapper;
    // users 保存users，SysUserServiceImpl 类型。在 register 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysUserServiceImpl users;
    // captcha 保存图形验证码，CaptchaService 类型。在 verifyCaptcha 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final CaptchaService captcha;
    // mail 保存mail，JavaMailSender 类型。在 sendCode 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final JavaMailSender mail;
    // mailEnabled 保存mail启用开关，boolean 真/假开关。在 sendCode 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final boolean mailEnabled;
    // from 保存发件地址，String 文本，保留字符形式。在 sendCode 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final String from;
    // clock 保存时间来源，Clock 类型。在 register、sendCode、reset 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final Clock clock;
    // random 保存random，SecureRandom 类型。在 sendCode 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SecureRandom random = new SecureRandom();
    // challenges 保存challenges，Map 键值表，两个泛型参数分别限定键和值 Map<String, Challenge>。在 sendCode、reset、clean、ensureCapacity 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    // Map<K,V> 用键快速定位值。验证码表按归一化用户名保存 Challenge，频率表按操作和来源组成的键保存 Rate。
    // HashMap 存在当前 JVM 内存；三个公开业务方法用同一对象的 synchronized 锁串行修改这两个表。
    private final Map<String, Challenge> challenges = new HashMap<>();
    // rates 保存rates，Map 键值表，两个泛型参数分别限定键和值 Map<String, Rate>。在 sendCode、clean、ensureCapacity、limit 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final Map<String, Rate> rates = new HashMap<>();

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysUserMapper），users（users，SysUserServiceImpl），captcha（图形验证码，CaptchaService），mail（mail，ObjectProvider<JavaMailSender>），enabled（启用开关，boolean），from（发件地址，String）。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    // 参数 enabled 上的 @Value。从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    // 参数 from 上的 @Value。从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    @Autowired
    public AccountService(SysUserMapper mapper, SysUserServiceImpl users, CaptchaService captcha,
                          ObjectProvider<JavaMailSender> mail,
                          @Value("${gouyan.account.mail-enabled:false}") boolean enabled,
                          @Value("${gouyan.account.mail-from:}") String from) {
        // this(...) 调用同类的另一个构造器。ObjectProvider 允许取不到邮件组件时得到 null，生产入口传入 UTC 时钟。
        this(mapper, users, captcha, mail.getIfAvailable(), enabled, from, Clock.systemUTC());
    }

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysUserMapper），users（users，SysUserServiceImpl），captcha（图形验证码，CaptchaService），mail（mail，JavaMailSender），enabled（启用开关，boolean），from（发件地址，String），clock（时间来源，Clock）。
    AccountService(SysUserMapper mapper, SysUserServiceImpl users, CaptchaService captcha,
                   JavaMailSender mail, boolean enabled, String from, Clock clock) {
        this.mapper = mapper;
        this.users = users;
        this.captcha = captcha;
        this.mail = mail;
        this.mailEnabled = enabled;
        this.from = from;
        this.clock = clock;
    }

    // 注册账号。方法中调用 request.getPassword、request.getConfirmPassword、request.getCaptchaVerification、clock.millis、user.setUserName。参数 request（请求，AccountRequests.Register），address（来源地址，String）。返回 void（无结果值）。
    public synchronized void register(AccountRequests.Register request, String address) {
        // 注册调用链：AccountController → 本方法 → SysUserServiceImpl.add → SysUserMapper.add → 用户表。
        // 先校验密码和图形验证码，再消耗频率配额，最后构造实体并交给用户服务处理密码和持久化。
        validatePasswords(request.getPassword(), request.getConfirmPassword());
        verifyCaptcha(request.getCaptchaVerification());
        limit("register:" + address, 10, clock.millis());
        SysUser user = new SysUser();
        user.setUserName(request.getUserName().trim());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail().trim());
        user.setSex(request.getSex());
        user.setRoleId(3L);
        user.setUserPicture("[]");
        user.setInformation("{}");
        // if 检查 (users.add(user) != 1)，成立时抛出异常并中断本次处理。
        if (users.add(user) != 1) {
            throw new AuthenticationException("注册失败，请稍后重试");
        }
    }

    /**
     * 校验图形验证码和发送频率，将重置验证码发往账号绑定邮箱。
     * 新验证码仅在邮件发送成功后生效。校验状态保存在当前进程中。
     * @param request 含账号、邮箱和图形验证码凭证的请求
     * @param address 用于限流的请求来源地址
     */
    public synchronized void sendCode(AccountRequests.SendCode request, String address) {
        // if 检查 (!mailEnabled || mail == null || !StringUtils.hasText(from))，成立时抛出异常并中断本次处理。
        if (!mailEnabled || mail == null || !StringUtils.hasText(from)) {
            throw new AuthenticationException("找回密码邮件服务尚未配置，请联系管理员");
        }
        verifyCaptcha(request.getCaptchaVerification());
        long now = clock.millis();
        clean(now);
        limit("send-ip:" + address, 20, now);
        // Username-based rate limiting also covers nonexistent accounts and mismatched emails.
        // trim 与小写转换只用于内存索引，使频率计数不因首尾空白或大小写分散。
        String key = key(request.getUserName());
        limit("send-user:" + key, 5, now);
        Rate cooldown = rates.get("cooldown:" + key);
        // if 检查 (cooldown != null && now - cooldown.started < COOLDOWN)，成立时抛出异常并中断本次处理。
        if (cooldown != null && now - cooldown.started < COOLDOWN) {
            throw new AuthenticationException("请60秒后再获取验证码");
        }
        ensureCapacity();
        rates.put("cooldown:" + key, new Rate(now));
        SysUser user = mapper.findByName(request.getUserName().trim());
        // if 检查 (user == null || !emailMatches(user.getEmail(), request.getEmail()))，成立时立即返回并跳过后续语句。
        if (user == null || !emailMatches(user.getEmail(), request.getEmail())) {
            return; // Controller returns the same response without disclosing account existence.
        }
        // 把安全随机数格式化为六位字符串，前导零会保留。再生成 16 字节随机数据，与验证码一起计算摘要。
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
        byte[] nonce = new byte[16];
        random.nextBytes(nonce);
        Challenge pending = new Challenge(user.getUserId(), user.getEmail(), nonce,
                digest(code, nonce), now + TTL);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(user.getEmail());
        message.setSubject("狗眼电影 - 找回密码验证码");
        message.setText("您正在申请重置狗眼电影账号密码。\n验证码：" + code
                + "\n10分钟内有效，请勿向他人提供。若非本人操作，请忽略此邮件。");
        // try 包住可能失败的邮件发送；catch 把邮件库异常转换为账号业务异常，只有发送成功才替换已存的挑战。
        try {
            mail.send(message);
        // 捕获 try 中抛出的 MailException，进入下方的异常处理分支。
        } catch (MailException ex) {
            throw new AuthenticationException("邮件发送失败，请稍后重试或联系管理员");
        }
        // Only invalidate the old code after the replacement has actually been sent.
        challenges.put(key, pending);
    }

    /**
     * 校验邮箱与验证码摘要，并在修改密码前消费该验证码。
     * @param request 含账号、邮箱、验证码和新密码的请求
     * @param address 用于限制校验频率的请求来源地址
     */
    public synchronized void reset(AccountRequests.Reset request, String address) {
        validatePasswords(request.getPassword(), request.getConfirmPassword());
        long now = clock.millis();
        clean(now);
        limit("reset-ip:" + address, 60, now);
        String key = key(request.getUserName());
        Challenge challenge = challenges.get(key);
        // if 检查 (challenge == null)，成立时抛出异常并中断本次处理。
        if (challenge == null) {
            throw invalidCode();
        }
        // 先计入本次尝试，再核对邮箱和摘要。&& 从左向右执行，邮箱不匹配会跳过摘要比较。
        challenge.attempts++;
        boolean valid = emailMatches(challenge.email, request.getEmail())
                && MessageDigest.isEqual(challenge.hash, digest(request.getCode(), challenge.nonce));
        if (!valid || challenge.attempts > 5) {
            if (challenge.attempts >= 5) challenges.remove(key);
            throw invalidCode();
        }
        // Consume the code once; update only the password for the bound ID AND stored email.
        // 先移除挑战再写数据库，让同一验证码只能消费一次。Mapper 同时用用户 ID 和保存的邮箱限定更新范围。
        challenges.remove(key);
        // if 检查 (mapper.resetPassword(challenge.userId, ENCODER.encode(request.getPassword()), challenge.email) != 1)，成立时抛出异常并中断本次处理。
        if (mapper.resetPassword(challenge.userId, ENCODER.encode(request.getPassword()), challenge.email) != 1) {
            throw invalidCode();
        }
    }

    // 验证图形验证码凭证。方法中调用 value.setCaptchaType、value.setCaptchaVerification、captcha.verification、result.isSuccess。参数 verification（凭证，String）。返回 void（无结果值）。
    private void verifyCaptcha(String verification) {
        // if 检查 (!StringUtils.hasText(verification))，成立时抛出异常并中断本次处理。
        if (!StringUtils.hasText(verification)) {
            throw new AuthenticationException("请先完成图形验证码");
        }
        CaptchaVO value = new CaptchaVO();
        value.setCaptchaType("blockPuzzle");
        value.setCaptchaVerification(verification);
        ResponseModel result = captcha.verification(value);
        // if 检查 (result == null || !result.isSuccess())，成立时抛出异常并中断本次处理。
        if (result == null || !result.isSuccess()) {
            throw new AuthenticationException("图形验证码无效或已过期，请重新验证");
        }
    }

    // 检查密码长度和二次输入。方法中调用 password.length、password.equals。参数 password（密码，String），confirmation（confirmation，String）。返回 void（无结果值）。
    private void validatePasswords(String password, String confirmation) {
        // if 检查 (password == null || password.length() < 6 || password.length() > 16 || !password.equals(confirmation))，成立时抛出异常并中断本次处理。
        if (password == null || password.length() < 6 || password.length() > 16
                || !password.equals(confirmation)) {
            throw new AuthenticationException("密码须为6到16个字符，且两次输入一致");
        }
    }

    // 清理过期记录。方法中调用 challenges.entrySet、entry.getValue、rates.entrySet。参数 now（当前时间，long）。返回 void（无结果值）。
    private void clean(long now) {
        // entrySet 返回键值对视图；removeIf 的 Lambda 针对每一项计算过期条件，为 true 就把该项移出原 Map。
        challenges.entrySet().removeIf(entry -> entry.getValue().expires <= now);
        rates.entrySet().removeIf(entry -> now - entry.getValue().started >= TTL);
    }

    // 检查内存记录容量。方法中调用 challenges.size、rates.size。返回 void（无结果值）。
    private void ensureCapacity() {
        // if 检查 (challenges.size() >= CAPACITY || rates.size() >= CAPACITY)，成立时抛出异常并中断本次处理。
        if (challenges.size() >= CAPACITY || rates.size() >= CAPACITY) {
            throw new AuthenticationException("请求较多，请稍后重试");
        }
    }

    // 按键检查请求频率。方法中调用 rates.get、rates.put。参数 key（查找键，String），maximum（次数上限，int），now（当前时间，long）。返回 void（无结果值）。
    private void limit(String key, int maximum, long now) {
        clean(now);
        Rate rate = rates.get(key);
        if (rate == null) {
            ensureCapacity();
            rates.put(key, rate = new Rate(now));
        }
        // if 检查 (++rate.count > maximum)，成立时抛出异常并中断本次处理。
        if (++rate.count > maximum) {
            throw new AuthenticationException("操作过于频繁，请稍后重试");
        }
    }

    // key。方法中调用 name.trim。参数 name（名称，String）。返回 String。
    private String key(String name) { return name.trim().toLowerCase(Locale.ROOT); }
    // 比较绑定邮箱和输入邮箱。方法中调用 stored.equalsIgnoreCase、input.trim。参数 stored（stored，String），input（input，String）。返回 boolean。
    private boolean emailMatches(String stored, String input) {
        return StringUtils.hasText(stored) && input != null && stored.equalsIgnoreCase(input.trim());
    }
    // 创建验证码校验失败异常。返回 AuthenticationException。
    private AuthenticationException invalidCode() {
        return new AuthenticationException("验证码无效或已过期，请重新获取");
    }
    // 计算验证码摘要。方法中调用 hash.update、hash.digest、code.getBytes。参数 code（验证码，String），nonce（随机字节，byte[]）。返回 byte[]。
    private byte[] digest(String code, byte[] nonce) {
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            // 先给摘要算法喂入随机字节，再喂入按 UTF-8 编码的验证码；校验时使用同一份随机字节重复计算。
            hash.update(nonce);
            return hash.digest(code.getBytes(StandardCharsets.UTF_8));
        // 捕获 try 中抛出的 NoSuchAlgorithmException，进入下方的异常处理分支。
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // private 将访问限制在所属类内，static 表示由类持有或调用。承载 Rate 相关的类型和操作。
    private static class Rate {
        // started 保存起始时刻，long 基本整数类型，适合较大数值。在 sendCode、clean 中使用。final 限制再次赋值。
        final long started;
        // count 保存数量，int 基本整数类型。在 limit 中使用。。
        int count;
        // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 started（起始时刻，long）。
        Rate(long started) { this.started = started; }
    }
    // private 将访问限制在所属类内，static 表示由类持有或调用。承载 Challenge 相关的类型和操作。
    private static class Challenge {
        // userId 保存用户标识，Long 长整数对象，可表示缺失值 null。在 reset 中使用。final 限制再次赋值。
        final Long userId;
        // email 保存邮箱，String 文本，保留字符形式。在 reset 中使用。final 限制再次赋值。
        final String email;
        // nonce 保存随机字节，byte[] 字节数组。在 sendCode、reset、digest 中使用。final 限制再次赋值。
        final byte[] nonce;
        // hash 保存摘要，byte[] 字节数组。在 reset、digest 中使用。final 限制再次赋值。
        final byte[] hash;
        // expires 保存到期时刻，long 基本整数类型，适合较大数值。在 clean 中使用。final 限制再次赋值。
        final long expires;
        // attempts 保存尝试次数，int 基本整数类型。在 reset 中使用。。
        int attempts;
        // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 userId（用户标识，Long），email（邮箱，String），nonce（随机字节，byte[]），hash（摘要，byte[]），expires（到期时刻，long）。
        Challenge(Long userId, String email, byte[] nonce, byte[] hash, long expires) {
            this.userId = userId;
            this.email = email;
            this.nonce = nonce;
            this.hash = hash;
            this.expires = expires;
        }
    }
}
