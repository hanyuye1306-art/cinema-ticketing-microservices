/*
 * 所在模块：gouyan-actor。 包：com.gouyan.web.controller.actor。
 * 文件职责：测试类，用于检查相关代码在示例输入下的行为。
 * 阅读位置：从本类可继续追踪 SysActorDao、SysActorServiceImpl、SysActorMapper 的实现或映射。
 */
package com.gouyan.web.controller.actor;

import com.gouyan.common.exception.DataNotFoundException;
import com.gouyan.web.controller.actor.dao.SysActorDao;
import com.gouyan.web.controller.actor.service.impl.SysActorServiceImpl;
import com.gouyan.system.mapper.SysActorMapper;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ActorDeletionTest {
    // referencedActorStopsTheWholeBatchBeforeDeletingAnyRow。方法中调用 jdbc.queryForObject、service.delete。返回 void（无结果值）。
    // 标记 JUnit 测试方法；移除后测试运行器不会发现这个方法。
    @Test
    void referencedActorStopsTheWholeBatchBeforeDeletingAnyRow() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForObject(anyString(), eq(Integer.class), eq(42L))).thenReturn(1);
        SysActorMapper mapper = mock(SysActorMapper.class);
        SysActorServiceImpl service = new SysActorServiceImpl(new AdminDeleteGuard(jdbc), new SysActorDao(mapper));
        assertThrows(DataNotFoundException.class, () -> service.delete(new Long[]{41L, 42L}));
        verify(mapper, never()).delete(anyLong());
    }
}
