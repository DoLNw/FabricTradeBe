package org.jcwang.fabrictradebe.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FabricOrder {
    private String orderNo;
    private String customerOrderNo;
    private String orderType;
    private String productType;
    private String customerSystemNo;
    private String employeeNo;
    private String fabricTypeSystemNo;
    private String paymentMethod;
    private String priceUnit;
    private String currency;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private String packaging;
    private String afterFinishing;
    private String customerTag;
    private String remark;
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
