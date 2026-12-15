package org.jcwang.fabrictradebe.servier;

import java.util.List;

import org.jcwang.fabrictradebe.dao.FabricTypeMapper;
import org.jcwang.fabrictradebe.model.FabricType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FabricTypeService {
    private final FabricTypeMapper fabricTypeMapper;
    private final FabricNumberService numberService;

    public FabricTypeService(
            FabricTypeMapper fabricTypeMapper,
            FabricNumberService numberService) {
        this.fabricTypeMapper = fabricTypeMapper;
        this.numberService = numberService;
    }

    public List<FabricType> findAll() {
        return fabricTypeMapper.findAll();
    }

    public FabricType findByFabricTypeNo(String fabricTypeNo) {
        return fabricTypeMapper.findByFabricTypeNo(fabricTypeNo);
    }

    public String previewFabricTypeNo() {
        return numberService.preview(
                "fabric-type",
                "TWFZ",
                fabricTypeMapper.findMaxFabricTypeSequence("TWFZ"));
    }

    @Transactional
    public FabricType create(FabricType fabricType) {
        fabricType.setFabricTypeNo(numberService.reserve(
                "fabric-type",
                "TWFZ",
                fabricTypeMapper.findMaxFabricTypeSequence("TWFZ")));
        if (fabricTypeMapper.insert(fabricType) != 1) {
            throw new IllegalStateException("布种创建失败");
        }
        return fabricType;
    }

    public boolean update(String fabricTypeNo, FabricType fabricType) {
        if (fabricTypeMapper.findByFabricTypeNo(fabricTypeNo) == null) {
            return false;
        }
        fabricTypeMapper.update(fabricTypeNo, fabricType);
        return true;
    }

    public boolean logicDelete(String fabricTypeNo) {
        return fabricTypeMapper.logicDelete(fabricTypeNo) == 1;
    }
}
