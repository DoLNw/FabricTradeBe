package org.jcwang.fabrictradebe.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.jcwang.fabrictradebe.model.FabricOrderItem;

@Mapper
public interface FabricOrderItemMapper {
    @Select("""
            SELECT COALESCE(MAX(CAST(SUBSTRING(item_no, LENGTH(#{prefix}) + 1) AS UNSIGNED)), 0)
            FROM fabric_order_item_fat
            WHERE order_no = #{orderNo}
              AND item_no LIKE CONCAT(#{prefix}, '%')
            """)
    long findMaxItemSequence(
            @Param("orderNo") String orderNo,
            @Param("prefix") String prefix);

    @Select("""
            SELECT * FROM fabric_order_item_fat
            WHERE order_no = #{orderNo} AND is_deleted = 0
            ORDER BY item_no
            """)
    List<FabricOrderItem> findByOrderNo(@Param("orderNo") String orderNo);

    @Select("""
            SELECT * FROM fabric_order_item_fat
            WHERE order_no = #{orderNo} AND item_no = #{itemNo} AND is_deleted = 0
            """)
    FabricOrderItem findByOrderNoAndItemNo(
            @Param("orderNo") String orderNo,
            @Param("itemNo") String itemNo);

    @Insert("""
            INSERT INTO fabric_order_item_fat (
                item_no, order_no, pattern_no, pattern_name, order_pieces, order_kg,
                order_meters, quantity, input_pieces, input_kg, input_meters,
                reserve1, reserve2, reserve3, reserve4, reserve5, reserve6, reserve7,
                reserve8, reserve9, reserve10, create_by, update_by
            ) VALUES (
                #{itemNo}, #{orderNo}, #{patternNo}, #{patternName}, #{orderPieces}, #{orderKg},
                #{orderMeters}, #{quantity}, #{inputPieces}, #{inputKg}, #{inputMeters},
                #{reserve1}, #{reserve2}, #{reserve3}, #{reserve4}, #{reserve5}, #{reserve6},
                #{reserve7}, #{reserve8}, #{reserve9}, #{reserve10}, #{createBy}, #{updateBy}
            )
            """)
    int insert(FabricOrderItem item);

    @Update("""
            UPDATE fabric_order_item_fat
            SET pattern_no = #{item.patternNo},
                pattern_name = #{item.patternName},
                order_pieces = #{item.orderPieces},
                order_kg = #{item.orderKg},
                order_meters = #{item.orderMeters},
                quantity = #{item.quantity},
                input_pieces = #{item.inputPieces},
                input_kg = #{item.inputKg},
                input_meters = #{item.inputMeters},
                reserve1 = #{item.reserve1},
                reserve2 = #{item.reserve2},
                reserve3 = #{item.reserve3},
                reserve4 = #{item.reserve4},
                reserve5 = #{item.reserve5},
                reserve6 = #{item.reserve6},
                reserve7 = #{item.reserve7},
                reserve8 = #{item.reserve8},
                reserve9 = #{item.reserve9},
                reserve10 = #{item.reserve10},
                update_by = #{item.updateBy}
            WHERE item_no = #{itemNo} AND order_no = #{orderNo} AND is_deleted = 0
            """)
    int update(
            @Param("orderNo") String orderNo,
            @Param("itemNo") String itemNo,
            @Param("item") FabricOrderItem item);

    @Update("""
            UPDATE fabric_order_item_fat
            SET is_deleted = 1
            WHERE item_no = #{itemNo} AND order_no = #{orderNo} AND is_deleted = 0
            """)
    int logicDelete(
            @Param("orderNo") String orderNo,
            @Param("itemNo") String itemNo);

    @Update("""
            UPDATE fabric_order_item_fat
            SET is_deleted = 1
            WHERE order_no = #{orderNo} AND is_deleted = 0
            """)
    int logicDeleteByOrderNo(@Param("orderNo") String orderNo);
}
