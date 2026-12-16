/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysUserMapper、SysUserService 的实现或映射。
 */
package com.gouyan.system.service.impl;

import com.gouyan.common.utils.JwtUtil;
import com.gouyan.system.domin.LoginUser;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.domin.vo.SysUserVo;
import com.gouyan.system.mapper.SysUserMapper;
import com.gouyan.system.service.SysUserService;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.crypto.hash.Md5Hash;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service("sysUserService")
// public 允许其他类访问。与 SysUserService 建立接口关系，供调用方按约定使用。
public class SysUserServiceImpl implements SysUserService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    // PASSWORD_ENCODER 保存PASSWORD_ENCODER，BCryptPasswordEncoder 类型。在 add、update、login 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    // sysUserMapper 保存用户数据映射器，SysUserMapper 类型。在 findAll、findById、findByName、add 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysUserMapper sysUserMapper;

    // 查询符合条件的记录。方法中调用 sysUserMapper.findAll。参数 sysUser（用户，SysUser）。返回 记录集合，元素类型为 SysUser。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysUser> findAll(SysUser sysUser) {
        return sysUserMapper.findAll(sysUser);
    }

    // 按标识查询。方法中调用 sysUserMapper.findById。参数 id（标识，Long）。返回 SysUser。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    // 按名称查询。方法中调用 sysUserMapper.findByName。参数 userName（用户名称，String）。返回 SysUser。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysUser findByName(String userName) {
        return sysUserMapper.findByName(userName);
    }

    /**
     * 处理注册逻辑
     * @param sysUser
     * @return
     */
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysUser sysUser) {
        // if 检查 (!isUserNameUnique(sysUser.getUserName(), -1L))，成立时抛出异常并中断本次处理。
        if(!isUserNameUnique(sysUser.getUserName(), -1L)){
            throw new AuthenticationException("用户名重复");
        }
        sysUser.setPassword(PASSWORD_ENCODER.encode(sysUser.getPassword()));
        sysUser.setSalt(null);
        return sysUserMapper.add(sysUser);
    }

    // 更新已有记录。方法中调用 sysUser.getUserName、sysUser.getUserId、sysUserMapper.findById、sysUser.getPassword、sysUser.setPassword。参数 sysUser（用户，SysUser）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysUser sysUser) {
        // if 检查 (!isUserNameUnique(sysUser.getUserName(), sysUser.getUserId()))，成立时抛出异常并中断本次处理。
        if(!isUserNameUnique(sysUser.getUserName(), sysUser.getUserId())){
            throw new AuthenticationException("用户名重复");
        }
        SysUser originUser = sysUserMapper.findById(sysUser.getUserId());
        // if 检查 (originUser == null)，成立时抛出异常并中断本次处理。
        if(originUser == null){
            throw new AuthenticationException("用户不存在");
        }

        if (sysUser.getPassword() == null || sysUser.getPassword().isEmpty()) {
            // Passwords are write-only in API responses; profile edits do not send one.
            sysUser.setPassword(originUser.getPassword());
            sysUser.setSalt(originUser.getSalt());
        } else {
            sysUser.setPassword(PASSWORD_ENCODER.encode(sysUser.getPassword()));
            sysUser.setSalt(null);
        }
        if (sysUser.getSex() == null) {
            sysUser.setSex(originUser.getSex());
        }
        return sysUserMapper.update(sysUser);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysUserMapper.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysUser", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for (Long id : ids) {
            rows += sysUserMapper.delete(id);
        }
        return rows;
    }

    // 处理登录。方法中调用 sysUserMapper.findByName、sysUserVo.getUserName、user.getPassword、sysUserVo.getPassword、user.getSalt。参数 sysUserVo（用户Vo，SysUserVo）。返回 LoginUser。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public LoginUser login(SysUserVo sysUserVo) {
        //登录，先查询用户信息
        SysUser user = sysUserMapper.findByName(sysUserVo.getUserName());
        // if 检查 (user == null)，成立时抛出异常并中断本次处理。
        if(user == null){
            throw new AuthenticationException("用户名不存在");
        }

        //验证密码
        boolean passwordMatches;
        if (user.getPassword().startsWith("$2")) {
            passwordMatches = PASSWORD_ENCODER.matches(sysUserVo.getPassword(), user.getPassword());
        } else {
            // 兼容历史种子账号；新注册和改密账号均使用 BCrypt。
            Md5Hash md5Hash = new Md5Hash(sysUserVo.getPassword(), user.getSalt(), 1024);
            passwordMatches = user.getPassword().equals(md5Hash.toHex());
        }
        // if 检查 (!passwordMatches)，成立时抛出异常并中断本次处理。
        if(!passwordMatches){
            throw new AuthenticationException("用户名或密码错误");
        }

        //设置登录用户对象
        LoginUser loginUser = findLoginUser(sysUserVo);

        //颁发token
        String token = JwtUtil.sign(user.getUserName());
        loginUser.setToken(token);
        return loginUser;
    }


    // findLoginUser。方法中调用 sysUserMapper.findLoginUser。参数 sysUserVo（用户Vo，SysUserVo）。返回 LoginUser。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public LoginUser findLoginUser(SysUserVo sysUserVo) {
        return sysUserMapper.findLoginUser(sysUserVo);
    }

    // isUserNameUnique。方法中调用 sysUserMapper.findUsersByName、id.equals、userIds.isEmpty。参数 userName（用户名称，String），userId（用户标识，Long）。返回 boolean。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public boolean isUserNameUnique(String userName, Long userId) {
        List<Long> userIds = sysUserMapper.findUsersByName(userName);
        // for 依次遍历 userIds，每轮用 id 表示当前元素。
        for(Long id : userIds){
            // if 检查 (id.equals(userId))，成立时立即返回并跳过后续语句。
            if(id.equals(userId)){
                return true;
            }
        }
        return userIds.isEmpty();
    }
}
