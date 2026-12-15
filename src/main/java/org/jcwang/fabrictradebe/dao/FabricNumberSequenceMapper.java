package org.jcwang.fabrictradebe.dao;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FabricNumberSequenceMapper {
    @Insert("""
            INSERT INTO fabric_no_sequence (sequence_key, current_value)
            VALUES (#{sequenceKey}, #{initialValue})
            ON DUPLICATE KEY UPDATE
                current_value = GREATEST(current_value + 1, VALUES(current_value))
            """)
    int reserveNext(
            @Param("sequenceKey") String sequenceKey,
            @Param("initialValue") long initialValue);

    @Select("""
            SELECT current_value
            FROM fabric_no_sequence
            WHERE sequence_key = #{sequenceKey}
            """)
    Long findCurrentValue(@Param("sequenceKey") String sequenceKey);
}
