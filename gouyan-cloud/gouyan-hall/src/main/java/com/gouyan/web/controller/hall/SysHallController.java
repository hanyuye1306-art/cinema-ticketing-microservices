/*
 * 所在模块：gouyan-hall。 包：com.gouyan.web.controller.hall。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：从本类可继续追踪 SysHallService、SysSessionService 的实现或映射。
 */
package com.gouyan.web.controller.hall;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysHall;
import com.gouyan.system.domin.SysSession;
import com.gouyan.system.domin.vo.SysSessionVo;
import com.gouyan.web.controller.hall.service.SysHallService;
import com.gouyan.system.service.SysSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysHallController extends BaseController {
    // adminDeleteGuard 保存adminDeleteGuard，com.gouyan.system.service.impl.AdminDeleteGuard 类型。在 update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private com.gouyan.system.service.impl.AdminDeleteGuard adminDeleteGuard;

    // sysHallService 保存影厅业务服务，SysHallService 类型。在 findAll、findByPrimaryKey、add、update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysHallService sysHallService;

    // sysSessionService 保存场次业务服务，SysSessionService 类型。在 update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysSessionService sysSessionService;

    // 查询符合条件的记录。方法中调用 sysHallService.findAll。参数 sysHall（影厅，SysHall）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysHall")
    public ResponseResult findAll(SysHall sysHall){
        startPage();
        return getResult(sysHallService.findAll(sysHall));
    }

    // findByPrimaryKey。方法中调用 sysHall.setCinemaId、sysHall.setHallId、sysHallService.findByCinemaIdAndHallId。参数 cinemaId（影院标识，Long），hallId（影厅标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 cinemaId 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    // 参数 hallId 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysHall/{cinemaId}/{hallId}")
    public ResponseResult findByPrimaryKey(@PathVariable Long cinemaId, @PathVariable Long hallId){
        SysHall sysHall = new SysHall();
        sysHall.setCinemaId(cinemaId);
        sysHall.setHallId(hallId);
        return getResult(sysHallService.findByCinemaIdAndHallId(sysHall));
    }

    // 新增记录。方法中调用 sysHallService.add。参数 sysHall（影厅，SysHall）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 sysHall 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysHall 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysHall")
    public ResponseResult add(@Validated @RequestBody SysHall sysHall){
        return getResult(sysHallService.add(sysHall));
    }

    // 更新已有记录。方法中调用 sysHallService.findByCinemaIdAndHallId、sysHall.getRowNums、orgHall.getRowNums、sysHall.getSeatNumsRow、orgHall.getSeatNumsRow。参数 sysHall（影厅，SysHall）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 参数 sysHall 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysHall 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysHall")
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public ResponseResult update(@Validated @RequestBody SysHall sysHall){
        //查出原有影厅信息
        SysHall orgHall = sysHallService.findByCinemaIdAndHallId(sysHall);
        // if 检查 (orgHall == null)，成立时抛出异常并中断本次处理。
        if (orgHall == null) throw new com.gouyan.common.exception.DataNotFoundException("影厅不存在");
        boolean layoutChanged = !java.util.Objects.equals(sysHall.getRowNums(), orgHall.getRowNums())
                || !java.util.Objects.equals(sysHall.getSeatNumsRow(), orgHall.getSeatNumsRow())
                || !java.util.Objects.equals(sysHall.getRowStart(), orgHall.getRowStart());
        if (layoutChanged) adminDeleteGuard.checkHallLayout(sysHall.getCinemaId(), sysHall.getHallId());
        int rows = sysHallService.update(sysHall);
        if(rows > 0){
            //修改成功
            if(layoutChanged) {
                //同步更新对应场次的座位
                SysSessionVo sysSessionVo = new SysSessionVo();
                sysSessionVo.setCinemaId(sysHall.getCinemaId());
                sysSessionVo.setHallId(sysHall.getHallId());
                //查出该影厅的所有场次
                List<SysSession> sessions = sysSessionService.findByVo(sysSessionVo);
                if (!CollectionUtils.isEmpty(sessions)) {
                    //存在场次则更新座位信息
                    // for 依次遍历 sessions，每轮用 session 表示当前元素。
                    for (SysSession session : sessions) {
                        session.setSessionSeats(sysHall.getSeatState());
                        sysSessionService.update(session);
                    }
                }
            }
        }
        return getResult(rows);
    }

    // 删除指定记录。方法中调用 sysHallService.delete。参数 sysHalls（sysHalls，SysHall[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 sysHalls 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysHall/delete")
    public ResponseResult delete(@RequestBody SysHall[] sysHalls){
        return getResult(sysHallService.delete(sysHalls));
    }

}
