package org.jcwang.fabrictradebe.servier;

import org.jcwang.fabrictradebe.dao.FabricNumberSequenceMapper;
import org.springframework.stereotype.Service;

@Service
public class FabricNumberService {
    private final FabricNumberSequenceMapper sequenceMapper;

    public FabricNumberService(FabricNumberSequenceMapper sequenceMapper) {
        this.sequenceMapper = sequenceMapper;
    }

    public String preview(String sequenceKey, String prefix, long maximumExistingValue) {
        Long currentValue = sequenceMapper.findCurrentValue(sequenceKey);
        long nextValue = Math.max(
                maximumExistingValue + 1,
                currentValue == null ? 1 : currentValue + 1);
        return format(prefix, nextValue);
    }

    public String reserve(String sequenceKey, String prefix, long maximumExistingValue) {
        sequenceMapper.reserveNext(sequenceKey, maximumExistingValue + 1);
        Long currentValue = sequenceMapper.findCurrentValue(sequenceKey);
        if (currentValue == null) {
            throw new IllegalStateException("单号序列生成失败");
        }
        return format(prefix, currentValue);
    }

    static String format(String prefix, long sequence) {
        return prefix + String.format("%04d", sequence);
    }
}
