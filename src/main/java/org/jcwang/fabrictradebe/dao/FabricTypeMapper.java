package org.jcwang.fabrictradebe.dao;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.jcwang.fabrictradebe.model.FabricType;

@Mapper
public interface FabricTypeMapper {
    @Select("""
            SELECT COALESCE(MAX(CAST(SUBSTRING(fabric_type_no, LENGTH(#{prefix}) + 1) AS UNSIGNED)), 0)
            FROM fabric_type_fat
            WHERE fabric_type_no LIKE CONCAT(#{prefix}, '%')
            """)
    long findMaxFabricTypeSequence(@Param("prefix") String prefix);

    @Select("""
            SELECT * FROM fabric_type_fat
            WHERE is_deleted = 0
            ORDER BY fabric_type_no
            """)
    List<FabricType> findAll();

    @Select("""
            SELECT * FROM fabric_type_fat
            WHERE fabric_type_no = #{fabricTypeNo} AND is_deleted = 0
            """)
    FabricType findByFabricTypeNo(@Param("fabricTypeNo") String fabricTypeNo);

    @Insert("""
            INSERT INTO fabric_type_fat (
                fabric_type_no, fabric_type_name, reserve1, reserve2, reserve3, reserve4,
                reserve5, reserve6, reserve7, reserve8, reserve9, reserve10
            ) VALUES (
                #{fabricTypeNo}, #{fabricTypeName}, #{reserve1}, #{reserve2}, #{reserve3},
                #{reserve4}, #{reserve5}, #{reserve6}, #{reserve7}, #{reserve8}, #{reserve9},
                #{reserve10}
            )
            """)
    int insert(FabricType fabricType);

    @Update("""
            UPDATE fabric_type_fat
            SET fabric_type_name = #{fabricType.fabricTypeName},
                reserve1 = #{fabricType.reserve1},
                reserve2 = #{fabricType.reserve2},
                reserve3 = #{fabricType.reserve3},
                reserve4 = #{fabricType.reserve4},
                reserve5 = #{fabricType.reserve5},
                reserve6 = #{fabricType.reserve6},
                reserve7 = #{fabricType.reserve7},
                reserve8 = #{fabricType.reserve8},
                reserve9 = #{fabricType.reserve9},
                reserve10 = #{fabricType.reserve10}
            WHERE fabric_type_no = #{fabricTypeNo} AND is_deleted = 0
            """)
    int update(
            @Param("fabricTypeNo") String fabricTypeNo,
            @Param("fabricType") FabricType fabricType);

    @Update("""
            UPDATE fabric_type_fat
            SET is_deleted = 1
            WHERE fabric_type_no = #{fabricTypeNo} AND is_deleted = 0
            """)
    int logicDelete(@Param("fabricTypeNo") String fabricTypeNo);
}
