package org.jcwang.fabrictradebe.servier;

import java.util.List;

import org.jcwang.fabrictradebe.dao.FabricTypeMapper;
import org.jcwang.fabrictradebe.model.FabricType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    public FabricType findByFabricTypeSystemNo(String fabricTypeSystemNo) {
        return fabricTypeMapper.findByFabricTypeSystemNo(fabricTypeSystemNo);
    }

    public String previewFabricTypeSystemNo() {
        return numberService.preview(
                "fabric-type-system",
                "TWFZ",
                fabricTypeMapper.findMaxSystemSequence("TWFZ"));
    }

    @Transactional
    public FabricType create(FabricType fabricType) {
        validateFabricType(fabricType);
        fabricType.setFabricTypeSystemNo(numberService.reserve(
                "fabric-type-system",
                "TWFZ",
                fabricTypeMapper.findMaxSystemSequence("TWFZ")));
        if (fabricTypeMapper.insert(fabricType) != 1) {
            throw new IllegalStateException("布种创建失败");
        }
        return fabricType;
    }

    public boolean update(String fabricTypeSystemNo, FabricType fabricType) {
        if (fabricTypeMapper.findByFabricTypeSystemNo(fabricTypeSystemNo) == null) {
            return false;
        }
        validateFabricType(fabricType);
        return fabricTypeMapper.update(fabricTypeSystemNo, fabricType) == 1;
    }

    public boolean logicDelete(String fabricTypeSystemNo) {
        return fabricTypeMapper.logicDelete(fabricTypeSystemNo) == 1;
    }

    private static void validateFabricType(FabricType fabricType) {
        if (fabricType.getFabricTypeNo() == null || fabricType.getFabricTypeNo().isBlank()
                || fabricType.getFabricTypeName() == null || fabricType.getFabricTypeName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "布种编号和布种名称不能为空");
        }
    }
}
