/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.controller。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：从本类可继续追踪 SysMovieService 的实现或映射。
 */
package com.gouyan.movie.controller;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysMovie;
import com.gouyan.movie.entity.SysMovieVo;
import com.gouyan.movie.service.SysMovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Lombok 生成 log 日志字段；移除后对该字段的引用需要自行声明日志对象。
@Slf4j
// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysMovieController extends BaseController {

    // sysMovieService 保存电影业务服务，SysMovieService 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysMovieService sysMovieService;

    // serverPort 保存serverPort，Integer 整数对象，可表示缺失值 null。在 findById 中使用。private 将访问限制在所属类内。
    // 从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    @Value("${server.port}")
    private Integer serverPort;

    // demoDelayMs 保存demoDelayMs，Long 长整数对象，可表示缺失值 null。在 findById 中使用。private 将访问限制在所属类内。
    // 从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    @Value("${demo.movie.delay-ms:0}")
    private Long demoDelayMs;

    // 查询符合条件的记录。方法中调用 sysMovieService.findAll。参数 sysMovieVo（电影Vo，SysMovieVo）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysMovie")
    public ResponseResult findAll(SysMovieVo sysMovieVo){
        startPage();
        List<SysMovie> data = sysMovieService.findAll(sysMovieVo);
        return getResult(data);
    }

    // 按标识查询。方法中调用 log.info、sysMovieService.findById、result.put。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 网关、账单 Feign 客户端和 Ribbon 演示都可到达这个电影详情入口。
    // Controller → SysMovieServiceImpl.findById → SysMovieDao → SysMovieMapper（引用 SharedMovieMapper 的映射）→ 数据库。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysMovie/{id}")
    public ResponseResult findById(@PathVariable Long id) throws InterruptedException {
        if (demoDelayMs > 0) {
            log.info("Hystrix demo delay {} ms on gouyan-movie:{}", demoDelayMs, serverPort);
            Thread.sleep(demoDelayMs);
        }
        ResponseResult result = sysMovieService.findById(id);
        String servedBy = "gouyan-movie:" + serverPort;
        result.put("servedBy", servedBy);
        log.info("Movie {} query handled by {}", id, servedBy);
        return result;
    }

    // 新增记录。方法中调用 sysMovieService.add。参数 sysMovie（电影，SysMovie）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 sysMovie 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysMovie 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysMovie")
    public ResponseResult add(@Validated @RequestBody SysMovie sysMovie){
        return getResult(sysMovieService.add(sysMovie));
    }

    // 更新已有记录。方法中调用 sysMovieService.update。参数 sysMovie（电影，SysMovie）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 参数 sysMovie 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysMovie 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysMovie")
    public ResponseResult update(@Validated @RequestBody SysMovie sysMovie){
        return getResult(sysMovieService.update(sysMovie));
    }

    // 删除指定记录。方法中调用 sysMovieService.delete。参数 ids（ids，Long[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 DELETE 请求映射到方法；移除后此路径的 DELETE 请求不会经此映射进入方法。
    // 参数 ids 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @DeleteMapping("/sysMovie/{ids}")
    public ResponseResult delete(@PathVariable Long[] ids){
        return getResult(sysMovieService.delete(ids));
    }

    // findMovieById。方法中调用 sysMovieService.findMovieById。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 此路径走 SysMovieService.findMovieById → SysMovieDao.findMovieById → SysMovieMapper.xml 的 MovieMap。
    // 它把电影、演职人员、评论和分类组装成嵌套结构；与上面的通用详情路径使用不同的 SQL 映射。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysMovie/find/{id}")
    public ResponseResult findMovieById(@PathVariable Long id){
        return getResult(sysMovieService.findMovieById(id));
    }

    // findRankingList。方法中调用 sysMovieService.hotMovieList、sysMovieService.domesticBoxOfficeList、sysMovieService.europeanAndAmericanBoxOfficeList、sysMovieService.top100List。参数 listId（列表标识，Integer）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 listId 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysMovie/rankingList/{listId}")
    public ResponseResult findRankingList(@PathVariable Integer listId) {
        // if 检查 (listId <= 0 || listId > 4)，成立时立即返回并跳过后续语句。
        if(listId <= 0 || listId > 4){
            //暂时只支持4种榜单
            return ResponseResult.error("抱歉，暂时只支持4种榜单，id为[1,4]");
        }
        startPage();
        switch (listId) {
            case 1:
                return getResult(sysMovieService.hotMovieList());
            case 2:
                return getResult(sysMovieService.domesticBoxOfficeList());
            case 3:
                return getResult(sysMovieService.europeanAndAmericanBoxOfficeList());
            default:
                return getResult(sysMovieService.top100List());
        }
    }

}
