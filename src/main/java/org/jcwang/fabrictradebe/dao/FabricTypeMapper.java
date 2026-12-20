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
            SELECT COALESCE(MAX(CAST(SUBSTRING(fabric_type_system_no, LENGTH(#{prefix}) + 1) AS UNSIGNED)), 0)
            FROM fabric_type_fat
            WHERE fabric_type_system_no LIKE CONCAT(#{prefix}, '%')
            """)
    long findMaxSystemSequence(@Param("prefix") String prefix);

    @Select("""
            SELECT * FROM fabric_type_fat
            WHERE is_deleted = 0
            ORDER BY fabric_type_no, fabric_type_system_no
            """)
    List<FabricType> findAll();

    @Select("""
            SELECT * FROM fabric_type_fat
            WHERE fabric_type_system_no = #{fabricTypeSystemNo} AND is_deleted = 0
            """)
    FabricType findByFabricTypeSystemNo(
            @Param("fabricTypeSystemNo") String fabricTypeSystemNo);

    @Insert("""
            INSERT INTO fabric_type_fat (
                fabric_type_system_no, fabric_type_no, fabric_type_name,
                greige_yarn_composition, greige_warp_yarn, greige_weft_yarn,
                greige_twist, finished_weight, finished_width,
                reserve1, reserve2, reserve3, reserve4, reserve5,
                reserve6, reserve7, reserve8, reserve9, reserve10
            ) VALUES (
                #{fabricTypeSystemNo}, #{fabricTypeNo}, #{fabricTypeName},
                #{greigeYarnComposition}, #{greigeWarpYarn}, #{greigeWeftYarn},
                #{greigeTwist}, #{finishedWeight}, #{finishedWidth},
                #{reserve1}, #{reserve2}, #{reserve3}, #{reserve4}, #{reserve5},
                #{reserve6}, #{reserve7}, #{reserve8}, #{reserve9}, #{reserve10}
            )
            """)
    int insert(FabricType fabricType);

    @Update("""
            UPDATE fabric_type_fat
            SET fabric_type_no = #{fabricType.fabricTypeNo},
                fabric_type_name = #{fabricType.fabricTypeName},
                greige_yarn_composition = #{fabricType.greigeYarnComposition},
                greige_warp_yarn = #{fabricType.greigeWarpYarn},
                greige_weft_yarn = #{fabricType.greigeWeftYarn},
                greige_twist = #{fabricType.greigeTwist},
                finished_weight = #{fabricType.finishedWeight},
                finished_width = #{fabricType.finishedWidth},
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
            WHERE fabric_type_system_no = #{fabricTypeSystemNo} AND is_deleted = 0
            """)
    int update(
            @Param("fabricTypeSystemNo") String fabricTypeSystemNo,
            @Param("fabricType") FabricType fabricType);

    @Update("""
            UPDATE fabric_type_fat
            SET is_deleted = 1
            WHERE fabric_type_system_no = #{fabricTypeSystemNo} AND is_deleted = 0
            """)
    int logicDelete(@Param("fabricTypeSystemNo") String fabricTypeSystemNo);

    @Select("""
            SELECT COUNT(*) > 0
            FROM fabric_type_fat
            WHERE fabric_type_system_no = #{fabricTypeSystemNo} AND is_deleted = 0
            """)
    boolean existsActiveByFabricTypeSystemNo(
            @Param("fabricTypeSystemNo") String fabricTypeSystemNo);
}
