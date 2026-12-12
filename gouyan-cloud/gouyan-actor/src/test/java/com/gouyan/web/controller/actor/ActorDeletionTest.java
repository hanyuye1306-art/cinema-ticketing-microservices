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
