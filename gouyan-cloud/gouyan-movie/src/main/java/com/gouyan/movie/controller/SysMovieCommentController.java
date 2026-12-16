/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.controller。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：从本类可继续追踪 SysMovieCommentService 的实现或映射。
 */
package com.gouyan.movie.controller;

import com.gouyan.common.exception.DataNotFoundException;
import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysMovieComment;
import com.gouyan.movie.service.SysMovieCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.Map;
import java.util.List;

// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysMovieCommentController extends BaseController {

    // jdbc 保存jdbc，JdbcTemplate 类型。在 lockMovie、refreshRating 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired private JdbcTemplate jdbc;

    // sysMovieCommentService 保存电影评论业务服务，SysMovieCommentService 类型。在 findAll、findByMovieId、findByUserId、add 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysMovieCommentService sysMovieCommentService;

    // 查询符合条件的记录。方法中调用 sysMovieCommentService.findAll。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysMovieComment")
    public ResponseResult findAll(){
        startPage();
        List<SysMovieComment> data = sysMovieCommentService.findAll();
        return getResult(data);
    }

    // findByMovieId。方法中调用 sysMovieCommentService.findByMovieId。参数 movieId（电影标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 movieId 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysMovieComment/{movieId}")
    public ResponseResult findByMovieId(@PathVariable Long movieId){
        return getResult(sysMovieCommentService.findByMovieId(movieId));
    }

    // findByUserId。方法中调用 sysMovieCommentService.findByUserId。参数 userId（用户标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 userId 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysUserComment/{userId}")
    public ResponseResult findByUserId(@PathVariable Long userId){
        return getResult(sysMovieCommentService.findByUserId(userId));
    }

    // 新增记录。方法中调用 comment.getMovieId、sysMovieCommentService.add。参数 comment（评论，SysMovieComment）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 comment 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 comment 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysMovieComment")
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult add(@Validated @RequestBody SysMovieComment comment) {
        lockMovie(comment.getMovieId());
        validateScore(comment);
        int rows = sysMovieCommentService.add(comment);
        refreshRating(comment.getMovieId());
        return getResult(rows);
    }

    // 更新已有记录。方法中调用 comment.getMovieId、sysMovieCommentService.findOne、sysMovieCommentService.update。参数 comment（评论，SysMovieComment）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 参数 comment 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 comment 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysMovieComment")
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult update(@Validated @RequestBody SysMovieComment comment) {
        lockMovie(comment.getMovieId());
        validateScore(comment);
        // if 检查 (sysMovieCommentService.findOne(comment) == null)，成立时抛出异常并中断本次处理。
        if (sysMovieCommentService.findOne(comment) == null) throw new DataNotFoundException("原评论不存在，请刷新列表");
        int rows = sysMovieCommentService.update(comment);
        refreshRating(comment.getMovieId());
        return getResult(rows);
    }

    // 删除指定记录。方法中调用 pk.getMovieId、movieIds.add、movieIds.forEach、sysMovieCommentService.findOne、sysMovieCommentService.delete。参数 pks（pks，SysMovieComment[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 pks 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysMovieComment/delete")
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult delete(@RequestBody SysMovieComment[] pks) {
        // if 检查 (pks == null || pks.length == 0)，成立时抛出异常并中断本次处理。
        if (pks == null || pks.length == 0) throw new DataNotFoundException("请选择需要删除的评论");
        java.util.TreeSet<Long> movieIds = new java.util.TreeSet<>();
        // for 依次遍历 pks，每轮用 pk 表示当前元素。
        for (SysMovieComment pk : pks) {
            // if 检查 (pk == null || pk.getMovieId() == null)，成立时抛出异常并中断本次处理。
            if (pk == null || pk.getMovieId() == null) throw new DataNotFoundException("评论标识无效");
            movieIds.add(pk.getMovieId());
        }
        movieIds.forEach(this::lockMovie);
        // for 依次遍历 pks，每轮用 pk 表示当前元素。
        for (SysMovieComment pk : pks) {
            // if 检查 (sysMovieCommentService.findOne(pk) == null)，成立时抛出异常并中断本次处理。
            if (sysMovieCommentService.findOne(pk) == null) throw new DataNotFoundException("评论已不存在，请刷新列表");
        }
        int rows = sysMovieCommentService.delete(pks);
        movieIds.forEach(this::refreshRating);
        return getResult(rows);
    }

    // validateScore。方法中调用 comment.getScore。参数 comment（评论，SysMovieComment）。返回 void（无结果值）。
    private void validateScore(SysMovieComment comment) {
        if (comment.getScore() == null || !Double.isFinite(comment.getScore()) || comment.getScore() < 0 || comment.getScore() > 10)
            throw new DataNotFoundException("评分必须在 0 到 10 之间");
    }

    // lockMovie。方法中调用 jdbc.queryForList。参数 movieId（电影标识，Long）。返回 void（无结果值）。
    private void lockMovie(Long movieId) {
        if (movieId == null || jdbc.queryForList("select movie_id from sys_movie where movie_id = ? for update", movieId).isEmpty())
            throw new DataNotFoundException("影片不存在");
    }

    // refreshRating。方法中调用 jdbc.queryForMap、jdbc.update、stats.get。参数 movieId（电影标识，Long）。返回 void（无结果值）。
    private void refreshRating(Long movieId) {
        Map<String, Object> stats = jdbc.queryForMap("select count(*) as total, coalesce(avg(score),0) as rating from sys_movie_comment where movie_id = ?", movieId);
        jdbc.update("update sys_movie set movie_rate_num = ?, movie_score = ? where movie_id = ?", stats.get("total"), stats.get("rating"), movieId);
    }
}
