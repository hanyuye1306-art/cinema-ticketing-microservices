/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill.service;

import com.gouyan.system.domin.vo.SysBillVo;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface BillPaymentService {

    // updateBill。调用方依赖此方法签名，运行时由实现提供行为。参数 sysBillVo（订单Vo，SysBillVo）。返回 int。
    int updateBill(SysBillVo sysBillVo);
}
