package org.jcwang.fabrictradebe.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.jcwang.fabrictradebe.model.FabricEmployee;

@Mapper
public interface FabricEmployeeMapper {
    @Select("""
            SELECT COALESCE(MAX(CAST(SUBSTRING(employee_no, LENGTH(#{prefix}) + 1) AS UNSIGNED)), 0)
            FROM fabric_employee_fat
            WHERE employee_no LIKE CONCAT(#{prefix}, '%')
            """)
    long findMaxEmployeeSequence(@Param("prefix") String prefix);

    @Select("""
            SELECT * FROM fabric_employee_fat
            WHERE is_deleted = 0
            ORDER BY employee_no
            """)
    List<FabricEmployee> findAll();

    @Select("""
            SELECT * FROM fabric_employee_fat
            WHERE employee_no = #{employeeNo} AND is_deleted = 0
            """)
    FabricEmployee findByEmployeeNo(@Param("employeeNo") String employeeNo);

    @Insert("""
            INSERT INTO fabric_employee_fat (
                employee_no, employee_name, employee_type, employee_department, phone,
                address, remark, reserve1, reserve2, reserve3, reserve4, reserve5,
                reserve6, reserve7, reserve8, reserve9, reserve10
            ) VALUES (
                #{employeeNo}, #{employeeName}, #{employeeType}, #{employeeDepartment}, #{phone},
                #{address}, #{remark}, #{reserve1}, #{reserve2}, #{reserve3}, #{reserve4},
                #{reserve5}, #{reserve6}, #{reserve7}, #{reserve8}, #{reserve9}, #{reserve10}
            )
            """)
    int insert(FabricEmployee employee);

    @Update("""
            UPDATE fabric_employee_fat
            SET employee_name = #{employee.employeeName},
                employee_type = #{employee.employeeType},
                employee_department = #{employee.employeeDepartment},
                phone = #{employee.phone},
                address = #{employee.address},
                remark = #{employee.remark},
                reserve1 = #{employee.reserve1},
                reserve2 = #{employee.reserve2},
                reserve3 = #{employee.reserve3},
                reserve4 = #{employee.reserve4},
                reserve5 = #{employee.reserve5},
                reserve6 = #{employee.reserve6},
                reserve7 = #{employee.reserve7},
                reserve8 = #{employee.reserve8},
                reserve9 = #{employee.reserve9},
                reserve10 = #{employee.reserve10}
            WHERE employee_no = #{employeeNo} AND is_deleted = 0
            """)
    int update(
            @Param("employeeNo") String employeeNo,
            @Param("employee") FabricEmployee employee);

    @Update("""
            UPDATE fabric_employee_fat
            SET is_deleted = 1
            WHERE employee_no = #{employeeNo} AND is_deleted = 0
            """)
    int logicDelete(@Param("employeeNo") String employeeNo);
}
