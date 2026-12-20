package org.jcwang.fabrictradebe.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.jcwang.fabrictradebe.model.FabricOrder;

@Mapper
public interface FabricOrderMapper {
    @Select("""
            SELECT COALESCE(MAX(CAST(SUBSTRING(order_no, LENGTH(#{prefix}) + 1) AS UNSIGNED)), 0)
            FROM fabric_order_fat
            WHERE order_no LIKE CONCAT(#{prefix}, '%')
            """)
    long findMaxOrderSequence(@Param("prefix") String prefix);

    @Select("""
            SELECT * FROM fabric_order_fat
            WHERE is_deleted = 0
            ORDER BY order_date DESC, order_no DESC
            """)
    List<FabricOrder> findAll();

    @Select("""
            SELECT * FROM fabric_order_fat
            WHERE order_no = #{orderNo} AND is_deleted = 0
            """)
    FabricOrder findByOrderNo(@Param("orderNo") String orderNo);

    @Insert("""
            INSERT INTO fabric_order_fat (
                order_no, customer_order_no, order_type, product_type, customer_system_no,
                employee_no, fabric_type_system_no, payment_method, price_unit, currency,
                order_date, delivery_date, delivery_address, packaging, after_finishing,
                customer_tag, remark, reserve1, reserve2, reserve3, reserve4, reserve5,
                reserve6, reserve7, reserve8, reserve9, reserve10, create_by, update_by
            ) VALUES (
                #{orderNo}, #{customerOrderNo}, #{orderType}, #{productType}, #{customerSystemNo},
                #{employeeNo}, #{fabricTypeSystemNo}, #{paymentMethod}, #{priceUnit}, #{currency},
                #{orderDate}, #{deliveryDate}, #{deliveryAddress}, #{packaging}, #{afterFinishing},
                #{customerTag}, #{remark}, #{reserve1}, #{reserve2}, #{reserve3}, #{reserve4},
                #{reserve5}, #{reserve6}, #{reserve7}, #{reserve8}, #{reserve9}, #{reserve10},
                #{createBy}, #{updateBy}
            )
            """)
    int insert(FabricOrder order);

    @Update("""
            UPDATE fabric_order_fat
            SET customer_order_no = #{order.customerOrderNo},
                order_type = #{order.orderType},
                product_type = #{order.productType},
                customer_system_no = #{order.customerSystemNo},
                employee_no = #{order.employeeNo},
                fabric_type_system_no = #{order.fabricTypeSystemNo},
                payment_method = #{order.paymentMethod},
                price_unit = #{order.priceUnit},
                currency = #{order.currency},
                order_date = #{order.orderDate},
                delivery_date = #{order.deliveryDate},
                delivery_address = #{order.deliveryAddress},
                packaging = #{order.packaging},
                after_finishing = #{order.afterFinishing},
                customer_tag = #{order.customerTag},
                remark = #{order.remark},
                reserve1 = #{order.reserve1},
                reserve2 = #{order.reserve2},
                reserve3 = #{order.reserve3},
                reserve4 = #{order.reserve4},
                reserve5 = #{order.reserve5},
                reserve6 = #{order.reserve6},
                reserve7 = #{order.reserve7},
                reserve8 = #{order.reserve8},
                reserve9 = #{order.reserve9},
                reserve10 = #{order.reserve10},
                update_by = #{order.updateBy}
            WHERE order_no = #{orderNo} AND is_deleted = 0
            """)
    int update(@Param("orderNo") String orderNo, @Param("order") FabricOrder order);

    @Update("""
            UPDATE fabric_order_fat
            SET is_deleted = 1
            WHERE order_no = #{orderNo} AND is_deleted = 0
            """)
    int logicDelete(@Param("orderNo") String orderNo);
}
