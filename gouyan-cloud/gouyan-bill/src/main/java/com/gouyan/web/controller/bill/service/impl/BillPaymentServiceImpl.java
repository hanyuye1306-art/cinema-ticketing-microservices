/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysBillMapper、SharedMovieMapper、SysSessionMapper、BillPaymentService 的实现或映射。
 */
package com.gouyan.web.controller.bill.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gouyan.common.exception.DataNotFoundException;
import com.gouyan.system.domin.SysBill;
import com.gouyan.system.domin.SysMovie;
import com.gouyan.system.domin.SysSession;
import com.gouyan.system.domin.vo.SysBillVo;
import com.gouyan.system.mapper.SysBillMapper;
import com.gouyan.system.mapper.SharedMovieMapper;
import com.gouyan.system.mapper.SysSessionMapper;
import com.gouyan.web.controller.bill.service.BillPaymentService;
import com.gouyan.web.controller.bill.service.OrderPaymentExpiredException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Date;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 BillPaymentService 建立接口关系，供调用方按约定使用。
public class BillPaymentServiceImpl implements BillPaymentService {

    // SEAT_PATTERN 保存SEAT_PATTERN，Pattern 类型。在 markPurchasedSeats 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final Pattern SEAT_PATTERN = Pattern.compile("(\\d+)排(\\d+)[号座]");

    // sysBillMapper 保存订单数据映射器，SysBillMapper 类型。在 updateBill 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysBillMapper sysBillMapper;
    // sysSessionMapper 保存场次数据映射器，SysSessionMapper 类型。在 updateBill 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysSessionMapper sysSessionMapper;
    // sysMovieMapper 保存电影数据映射器，SharedMovieMapper 类型。在 updateBill 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SharedMovieMapper sysMovieMapper;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 sysBillMapper（订单数据映射器，SysBillMapper），sysSessionMapper（场次数据映射器，SysSessionMapper），sysMovieMapper（电影数据映射器，SharedMovieMapper）。
    public BillPaymentServiceImpl(SysBillMapper sysBillMapper,
                                  SysSessionMapper sysSessionMapper,
                                  SharedMovieMapper sysMovieMapper) {
        this.sysBillMapper = sysBillMapper;
        this.sysSessionMapper = sysSessionMapper;
        this.sysMovieMapper = sysMovieMapper;
    }

    // updateBill。方法中调用 sysBillVo.getSysBill、sysBillMapper.findByIdForUpdate、requestedBill.getBillId、requestedBill.getBillState、persistedBill.getBillState。参数 sysBillVo（订单Vo，SysBillVo）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    // 前台订单详情提交支付，BillDetail.vue 将订单包装为 sysBill 后 PUT /sysBill。
    // 锁订单行并检查状态与时限，锁关联场次行，再更新订单、座位图、已售数和电影票房。
    // 电影票房走读取后计算再写回，不同场次并发更新同一电影时须核实是否会丢失累计。
    public int updateBill(SysBillVo sysBillVo) {
        // if 检查 (sysBillVo == null || sysBillVo.getSysBill() == null || sysBillVo.getSysBill().getBillId() == null)，成立时抛出异常并中断本次处理。
        if (sysBillVo == null || sysBillVo.getSysBill() == null
                || sysBillVo.getSysBill().getBillId() == null) {
            throw new DataNotFoundException("订单信息不能为空");
        }

        SysBill requestedBill = sysBillVo.getSysBill();
        // FOR UPDATE 在事务结束前锁住订单行，使针对同一个订单的支付尝试依次校验状态。
        SysBill persistedBill = sysBillMapper.findByIdForUpdate(requestedBill.getBillId());
        // if 检查 (persistedBill == null)，成立时抛出异常并中断本次处理。
        if (persistedBill == null) {
            throw new DataNotFoundException("订单不存在");
        }

        // Boolean.TRUE.equals 能安全处理 null；未请求置为已支付时，仅用原订单的用户、场次和座位继续普通更新。
        if (!Boolean.TRUE.equals(requestedBill.getBillState())) {
            // if 检查 (Boolean.TRUE.equals(persistedBill.getBillState()))，成立时抛出异常并中断本次处理。
            if (Boolean.TRUE.equals(persistedBill.getBillState())) {
                throw new DataNotFoundException("已支付订单不能直接改回未支付，请通过退款业务处理");
            }
            requestedBill.setUserId(persistedBill.getUserId());
            requestedBill.setSessionId(persistedBill.getSessionId());
            requestedBill.setSeats(persistedBill.getSeats());
            return sysBillMapper.update(requestedBill);
        }

        // 已支付订单重复提交时直接返回成功，避免重复占座和重复累计票房。
        if (Boolean.TRUE.equals(persistedBill.getBillState())) {
            return 1;
        }
        if (persistedBill.getBillDate() != null
                && new Date().getTime() - persistedBill.getBillDate().getTime() > 15 * 60 * 1000L) {
            throw new OrderPaymentExpiredException();
        }

        // 锁住场次行，使同一场次的并发付款在更新座位前读取已有售座结果。再用场次的 movieId 查电影。
        SysSession session = sysSessionMapper.findOneForUpdate(persistedBill.getSessionId());
        // if 检查 (session == null)，成立时抛出异常并中断本次处理。
        if (session == null) {
            throw new DataNotFoundException("订单关联的场次不存在，支付已取消");
        }
        SysMovie movie = sysMovieMapper.findOne(session.getMovieId());
        // if 检查 (movie == null)，成立时抛出异常并中断本次处理。
        if (movie == null) {
            throw new DataNotFoundException("订单关联的电影不存在，支付已取消");
        }
        requestedBill.setSessionId(persistedBill.getSessionId());
        // if 检查 (sysBillMapper.update(requestedBill) != 1)，成立时抛出异常并中断本次处理。
        if (sysBillMapper.update(requestedBill) != 1) {
            throw new IllegalStateException("订单支付状态更新失败");
        }

        // 使用数据库中订单保存的座位，不以请求提交内容作为售座依据。统计返回售出的数量，并累计到场次已售数。
        int seatCount = markPurchasedSeats(session, persistedBill.getSeats());
        session.setSeatNums((session.getSeatNums() == null ? 0 : session.getSeatNums()) + seatCount);
        // if 检查 (sysSessionMapper.update(session) != 1)，成立时抛出异常并中断本次处理。
        if (sysSessionMapper.update(session) != 1) {
            throw new IllegalStateException("场次座位更新失败");
        }

        // 本次票房增量为本单座位数乘以场次票价。任一更新行数异常时抛出异常，由外层事务回滚此前更新。
        movie.setMovieBoxOffice(movie.getMovieBoxOffice() + seatCount * session.getSessionPrice());
        // if 检查 (sysMovieMapper.update(movie) != 1)，成立时抛出异常并中断本次处理。
        if (sysMovieMapper.update(movie) != 1) {
            throw new IllegalStateException("电影票房更新失败");
        }
        return 1;
    }

    /**
     * 以数据库中的场次座位为准完成占座，拒绝前端伪造的整份座位图和重复售卖。
     */
    // 从订单解析行列，列号转换为零基索引。状态 1 或 3 拒绝购买，其余命中的座位置为 3。
    // 缺行、越界或重复选中已置为 3 的同一座位都会抛异常，外层事务负责回滚。
    private int markPurchasedSeats(SysSession session, String purchasedSeats) {
        JSONObject seatMap = JSON.parseObject(session.getSessionSeats());
        JSONArray seats = JSON.parseArray(purchasedSeats);
        // if 检查 (seats == null || seats.isEmpty())，成立时抛出异常并中断本次处理。
        if (seats == null || seats.isEmpty()) {
            throw new DataNotFoundException("订单座位不能为空");
        }
        // for 依次遍历 seats，每轮用 value 表示当前元素。
        for (Object value : seats) {
            Matcher matcher = SEAT_PATTERN.matcher(String.valueOf(value));
            // if 检查 (!matcher.matches())，成立时抛出异常并中断本次处理。
            if (!matcher.matches()) {
                throw new DataNotFoundException("订单座位格式错误");
            }
            // 正则的第一个捕获组是排号，用于取该排数组；第二个是列号，减 1 后变成从 0 开始的下标。
            JSONArray row = seatMap.getJSONArray(matcher.group(1));
            int columnIndex = Integer.parseInt(matcher.group(2)) - 1;
            // if 检查 (row == null || columnIndex < 0 || columnIndex >= row.size())，成立时抛出异常并中断本次处理。
            if (row == null || columnIndex < 0 || columnIndex >= row.size()) {
                throw new DataNotFoundException("订单座位不存在");
            }
            int state = row.getIntValue(columnIndex);
            // if 检查 (state == 1 || state == 3)，成立时抛出异常并中断本次处理。
            if (state == 1 || state == 3) {
                throw new IllegalStateException("座位已不可购买，请重新选座");
            }
            row.set(columnIndex, 3);
        }
        session.setSessionSeats(seatMap.toJSONString());
        return seats.size();
    }
}
