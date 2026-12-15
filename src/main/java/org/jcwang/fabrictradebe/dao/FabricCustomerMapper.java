package org.jcwang.fabrictradebe.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.jcwang.fabrictradebe.model.FabricCustomer;

@Mapper
public interface FabricCustomerMapper {
    @Select("""
            SELECT COALESCE(MAX(CAST(SUBSTRING(customer_no, LENGTH(#{prefix}) + 1) AS UNSIGNED)), 0)
            FROM fabric_customer_fat
            WHERE customer_no LIKE CONCAT(#{prefix}, '%')
            """)
    long findMaxCustomerSequence(@Param("prefix") String prefix);

    @Select("""
            SELECT * FROM fabric_customer_fat
            WHERE is_deleted = 0
            ORDER BY customer_no
            """)
    List<FabricCustomer> findAll();

    @Select("""
            SELECT * FROM fabric_customer_fat
            WHERE customer_no = #{customerNo} AND is_deleted = 0
            """)
    FabricCustomer findByCustomerNo(@Param("customerNo") String customerNo);

    @Insert("""
            INSERT INTO fabric_customer_fat (
                customer_no, customer_name, phone, address, remark,
                reserve1, reserve2, reserve3, reserve4, reserve5,
                reserve6, reserve7, reserve8, reserve9, reserve10
            ) VALUES (
                #{customerNo}, #{customerName}, #{phone}, #{address}, #{remark},
                #{reserve1}, #{reserve2}, #{reserve3}, #{reserve4}, #{reserve5},
                #{reserve6}, #{reserve7}, #{reserve8}, #{reserve9}, #{reserve10}
            )
            """)
    int insert(FabricCustomer customer);

    @Update("""
            UPDATE fabric_customer_fat
            SET customer_name = #{customer.customerName},
                phone = #{customer.phone},
                address = #{customer.address},
                remark = #{customer.remark},
                reserve1 = #{customer.reserve1},
                reserve2 = #{customer.reserve2},
                reserve3 = #{customer.reserve3},
                reserve4 = #{customer.reserve4},
                reserve5 = #{customer.reserve5},
                reserve6 = #{customer.reserve6},
                reserve7 = #{customer.reserve7},
                reserve8 = #{customer.reserve8},
                reserve9 = #{customer.reserve9},
                reserve10 = #{customer.reserve10}
            WHERE customer_no = #{customerNo} AND is_deleted = 0
            """)
    int update(
            @Param("customerNo") String customerNo,
            @Param("customer") FabricCustomer customer);

    @Update("""
            UPDATE fabric_customer_fat
            SET is_deleted = 1
            WHERE customer_no = #{customerNo} AND is_deleted = 0
            """)
    int logicDelete(@Param("customerNo") String customerNo);
}
