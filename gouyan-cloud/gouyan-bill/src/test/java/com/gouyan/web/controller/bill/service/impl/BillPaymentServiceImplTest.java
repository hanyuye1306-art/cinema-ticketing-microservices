/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service.impl。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从本类可继续追踪 SysBillMapper、SharedMovieMapper、SysSessionMapper 的实现或映射。
 */
package com.gouyan.web.controller.bill.service.impl;

import com.gouyan.common.exception.DataNotFoundException;
import com.gouyan.system.domin.SysBill;
import com.gouyan.system.domin.SysMovie;
import com.gouyan.system.domin.SysSession;
import com.gouyan.system.domin.vo.SysBillVo;
import com.gouyan.system.mapper.SysBillMapper;
import com.gouyan.system.mapper.SharedMovieMapper;
import com.gouyan.system.mapper.SysSessionMapper;
import com.gouyan.web.controller.bill.service.OrderPaymentExpiredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class BillPaymentServiceImplTest {

    // billMapper 保存订单数据映射器，SysBillMapper 类型。在 setUp、paidBillCannotBeChangedBackToUnpaidWithoutRefund、missingSessionDoesNotMarkBillAsPaid、expiredUnpaidBillReturnsBusinessErrorBeforeAnyWrite 中使用。private 将访问限制在所属类内。
    private SysBillMapper billMapper;
    // sessionMapper 保存场次数据映射器，SysSessionMapper 类型。在 setUp、missingSessionDoesNotMarkBillAsPaid、expiredUnpaidBillReturnsBusinessErrorBeforeAnyWrite、repeatedPaymentIsIdempotent 中使用。private 将访问限制在所属类内。
    private SysSessionMapper sessionMapper;
    // movieMapper 保存电影数据映射器，SharedMovieMapper 类型。在 setUp、missingSessionDoesNotMarkBillAsPaid、expiredUnpaidBillReturnsBusinessErrorBeforeAnyWrite、repeatedPaymentIsIdempotent 中使用。private 将访问限制在所属类内。
    private SharedMovieMapper movieMapper;
    // paymentService 保存payment业务服务，BillPaymentServiceImpl 类型。在 setUp、paidBillCannotBeChangedBackToUnpaidWithoutRefund、missingSessionDoesNotMarkBillAsPaid、expiredUnpaidBillReturnsBusinessErrorBeforeAnyWrite 中使用。private 将访问限制在所属类内。
    private BillPaymentServiceImpl paymentService;

    // 设置Up。返回 void（无结果值）。
    // 每个测试方法执行前调用，准备测试数据；移除后测试需自行初始化。
    @BeforeEach
    void setUp() {
        billMapper = mock(SysBillMapper.class);
        sessionMapper = mock(SysSessionMapper.class);
        movieMapper = mock(SharedMovieMapper.class);
        paymentService = new BillPaymentServiceImpl(billMapper, sessionMapper, movieMapper);
    }

    // paidBillCannotBeChangedBackToUnpaidWithoutRefund。方法中调用 billMapper.findByIdForUpdate、request.getSysBill、paymentService.updateBill。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void paidBillCannotBeChangedBackToUnpaidWithoutRefund() {
        when(billMapper.findByIdForUpdate(1L)).thenReturn(bill(1L, true, 10L, "[\"1排1号\"]"));
        SysBillVo request = paymentRequest(1L, "{}");
        request.getSysBill().setBillState(false);
        assertThrows(DataNotFoundException.class, () -> paymentService.updateBill(request));
        verify(billMapper, never()).update(any(SysBill.class));
    }

    // missingSessionDoesNotMarkBillAsPaid。方法中调用 billMapper.findByIdForUpdate、sessionMapper.findOneForUpdate、paymentService.updateBill。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void missingSessionDoesNotMarkBillAsPaid() {
        SysBill persisted = bill(1L, false, 99L, "[\"1排1号\"]");
        when(billMapper.findByIdForUpdate(1L)).thenReturn(persisted);
        when(sessionMapper.findOneForUpdate(99L)).thenReturn(null);

        assertThrows(DataNotFoundException.class,
                () -> paymentService.updateBill(paymentRequest(1L, "{}")));

        verify(billMapper, never()).update(any(SysBill.class));
        verify(movieMapper, never()).update(any(SysMovie.class));
    }

    // expiredUnpaidBillReturnsBusinessErrorBeforeAnyWrite。方法中调用 persisted.setBillDate、billMapper.findByIdForUpdate、paymentService.updateBill、error.getMessage。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void expiredUnpaidBillReturnsBusinessErrorBeforeAnyWrite() {
        SysBill persisted = bill(1L, false, 10L, "[\"1排1号\"]");
        persisted.setBillDate(Date.from(Instant.now().minusSeconds(16 * 60)));
        when(billMapper.findByIdForUpdate(1L)).thenReturn(persisted);

        OrderPaymentExpiredException error = assertThrows(OrderPaymentExpiredException.class,
                () -> paymentService.updateBill(paymentRequest(1L, null)));

        assertEquals("订单已超过15分钟支付时限，请重新下单", error.getMessage());
        verify(billMapper, never()).update(any(SysBill.class));
        verifyNoInteractions(sessionMapper, movieMapper);
    }

    // repeatedPaymentIsIdempotent。方法中调用 billMapper.findByIdForUpdate、paymentService.updateBill。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void repeatedPaymentIsIdempotent() {
        SysBill persisted = bill(1L, true, 10L, "[\"1排1号\"]");
        when(billMapper.findByIdForUpdate(1L)).thenReturn(persisted);

        assertEquals(1, paymentService.updateBill(paymentRequest(1L, "{}")));

        verify(billMapper, never()).update(any(SysBill.class));
        verify(sessionMapper, never()).update(any(SysSession.class));
        verify(movieMapper, never()).update(any(SysMovie.class));
    }

    // successfulPaymentUpdatesBillSessionAndBoxOfficeOnce。方法中调用 session.setSessionId、session.setMovieId、session.setSessionPrice、session.setSessionSeats、movie.setMovieId。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void successfulPaymentUpdatesBillSessionAndBoxOfficeOnce() {
        SysBill persisted = bill(1L, false, 10L, "[\"1排1号\",\"1排2号\"]");
        SysSession session = new SysSession();
        session.setSessionId(10L);
        session.setMovieId(20L);
        session.setSessionPrice(35.0);
        session.setSessionSeats("{\"1\":[0,0]}");
        SysMovie movie = new SysMovie();
        movie.setMovieId(20L);
        movie.setMovieBoxOffice(100.0);
        when(billMapper.findByIdForUpdate(1L)).thenReturn(persisted);
        when(sessionMapper.findOneForUpdate(10L)).thenReturn(session);
        when(movieMapper.findOne(20L)).thenReturn(movie);
        when(billMapper.update(any(SysBill.class))).thenReturn(1);
        when(sessionMapper.update(any(SysSession.class))).thenReturn(1);
        when(movieMapper.update(any(SysMovie.class))).thenReturn(1);

        assertEquals(1, paymentService.updateBill(paymentRequest(1L, "{\"1\":[3,3]}")));

        ArgumentCaptor<SysMovie> movieCaptor = ArgumentCaptor.forClass(SysMovie.class);
        verify(movieMapper).update(movieCaptor.capture());
        assertEquals(170.0, movieCaptor.getValue().getMovieBoxOffice(), 0.001);
        assertEquals("{\"1\":[3,3]}", session.getSessionSeats());
    }

    // soldSeatIsRejectedBeforeAnyUpdate。方法中调用 session.setSessionId、session.setMovieId、session.setSessionPrice、session.setSessionSeats、movie.setMovieId。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void soldSeatIsRejectedBeforeAnyUpdate() {
        SysBill persisted = bill(1L, false, 10L, "[\"1排1号\"]");
        SysSession session = new SysSession();
        session.setSessionId(10L);
        session.setMovieId(20L);
        session.setSessionPrice(35.0);
        session.setSessionSeats("{\"1\":[3]}");
        SysMovie movie = new SysMovie();
        movie.setMovieId(20L);
        movie.setMovieBoxOffice(100.0);
        when(billMapper.findByIdForUpdate(1L)).thenReturn(persisted);
        when(sessionMapper.findOneForUpdate(10L)).thenReturn(session);
        when(movieMapper.findOne(20L)).thenReturn(movie);
        when(billMapper.update(any(SysBill.class))).thenReturn(1);

        assertThrows(IllegalStateException.class,
                () -> paymentService.updateBill(paymentRequest(1L, null)));
        verify(sessionMapper, never()).update(any(SysSession.class));
        verify(movieMapper, never()).update(any(SysMovie.class));
    }

    // billUpdateFailureStopsAllDownstreamUpdates。方法中调用 billMapper.update、paymentService.updateBill。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void billUpdateFailureStopsAllDownstreamUpdates() {
        prepareUnpaidPayment();
        when(billMapper.update(any(SysBill.class))).thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> paymentService.updateBill(paymentRequest(1L, "{\"1\":[3]}")));

        verify(sessionMapper, never()).update(any(SysSession.class));
        verify(movieMapper, never()).update(any(SysMovie.class));
    }

    // sessionUpdateFailureThrowsSoTransactionRollsBackBill。方法中调用 billMapper.update、sessionMapper.update、paymentService.updateBill。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void sessionUpdateFailureThrowsSoTransactionRollsBackBill() {
        prepareUnpaidPayment();
        when(billMapper.update(any(SysBill.class))).thenReturn(1);
        when(sessionMapper.update(any(SysSession.class))).thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> paymentService.updateBill(paymentRequest(1L, "{\"1\":[3]}")));

        verify(movieMapper, never()).update(any(SysMovie.class));
    }

    // movieUpdateFailureThrowsSoTransactionRollsBackBillAndSession。方法中调用 billMapper.update、sessionMapper.update、movieMapper.update、paymentService.updateBill。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void movieUpdateFailureThrowsSoTransactionRollsBackBillAndSession() {
        prepareUnpaidPayment();
        when(billMapper.update(any(SysBill.class))).thenReturn(1);
        when(sessionMapper.update(any(SysSession.class))).thenReturn(1);
        when(movieMapper.update(any(SysMovie.class))).thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> paymentService.updateBill(paymentRequest(1L, "{\"1\":[3]}")));
    }

    // prepareUnpaidPayment。方法中调用 session.setSessionId、session.setMovieId、session.setSessionPrice、session.setSessionSeats、movie.setMovieId。返回 void（无结果值）。
    private void prepareUnpaidPayment() {
        SysBill persisted = bill(1L, false, 10L, "[\"1排1号\"]");
        SysSession session = new SysSession();
        session.setSessionId(10L);
        session.setMovieId(20L);
        session.setSessionPrice(35.0);
        session.setSessionSeats("{\"1\":[0]}");
        SysMovie movie = new SysMovie();
        movie.setMovieId(20L);
        movie.setMovieBoxOffice(100.0);
        when(billMapper.findByIdForUpdate(1L)).thenReturn(persisted);
        when(sessionMapper.findOneForUpdate(10L)).thenReturn(session);
        when(movieMapper.findOne(20L)).thenReturn(movie);
    }

    // paymentRequest。方法中调用 requested.setBillId、requested.setBillState、request.setSysBill、request.setSessionSeats。参数 billId（订单标识，Long），sessionSeats（场次Seats，String）。返回 SysBillVo。
    private SysBillVo paymentRequest(Long billId, String sessionSeats) {
        SysBill requested = new SysBill();
        requested.setBillId(billId);
        requested.setBillState(true);
        SysBillVo request = new SysBillVo();
        request.setSysBill(requested);
        request.setSessionSeats(sessionSeats);
        return request;
    }

    // bill。方法中调用 bill.setBillId、bill.setBillState、bill.setSessionId、bill.setSeats。参数 id（标识，Long），paid（paid，boolean），sessionId（场次标识，Long），seats（seats，String）。返回 SysBill。
    private SysBill bill(Long id, boolean paid, Long sessionId, String seats) {
        SysBill bill = new SysBill();
        bill.setBillId(id);
        bill.setBillState(paid);
        bill.setSessionId(sessionId);
        bill.setSeats(seats);
        return bill;
    }
}
