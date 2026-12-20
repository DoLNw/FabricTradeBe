package org.jcwang.fabrictradebe.model;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FabricType {
    private String fabricTypeSystemNo;
    private String fabricTypeNo;
    private String fabricTypeName;
    private String greigeYarnComposition;
    private String greigeWarpYarn;
    private String greigeWeftYarn;
    private String greigeTwist;
    private String finishedWeight;
    private String finishedWidth;
    private String reserve1;
    private String reserve2;
    private String reserve3;
    private String reserve4;
    private String reserve5;
    private String reserve6;
    private String reserve7;
    private String reserve8;
    private String reserve9;
    private String reserve10;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
}
