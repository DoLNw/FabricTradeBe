package org.jcwang.fabrictradebe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FabricOrderItem {
    private String itemNo;
    private String orderNo;
    private String patternNo;
    private String patternName;
    private BigDecimal orderPieces;
    private BigDecimal orderKg;
    private BigDecimal orderMeters;
    private BigDecimal quantity;
    private BigDecimal inputPieces;
    private BigDecimal inputKg;
    private BigDecimal inputMeters;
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
    private Long createBy;
    private LocalDateTime createTime;
    private Long updateBy;
    private LocalDateTime updateTime;
    private Integer isDeleted;
}
