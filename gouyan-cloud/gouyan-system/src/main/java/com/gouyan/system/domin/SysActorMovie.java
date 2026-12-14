package com.gouyan.system.domin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class SysActorMovie implements Serializable {

    private static final long serialVersionUID = -4014768153428066842L;
    private static final Long SerialVersionUID = 1L;

    private Long movieId;

    private Long actorId;

    private Long actorRoleId;
}
