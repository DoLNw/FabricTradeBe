package org.jcwang.fabrictradebe.servier;

import java.util.List;

import org.jcwang.fabrictradebe.dao.FabricEmployeeMapper;
import org.jcwang.fabrictradebe.model.FabricEmployee;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FabricEmployeeService {
    private final FabricEmployeeMapper employeeMapper;
    private final FabricNumberService numberService;

    public FabricEmployeeService(
            FabricEmployeeMapper employeeMapper,
            FabricNumberService numberService) {
        this.employeeMapper = employeeMapper;
        this.numberService = numberService;
    }

    public List<FabricEmployee> findAll() {
        return employeeMapper.findAll();
    }

    public FabricEmployee findByEmployeeNo(String employeeNo) {
        return employeeMapper.findByEmployeeNo(employeeNo);
    }

    public String previewEmployeeNo() {
        return numberService.preview(
                "employee",
                "TWYG",
                employeeMapper.findMaxEmployeeSequence("TWYG"));
    }

    @Transactional
    public FabricEmployee create(FabricEmployee employee) {
        employee.setEmployeeNo(numberService.reserve(
                "employee",
                "TWYG",
                employeeMapper.findMaxEmployeeSequence("TWYG")));
        if (employeeMapper.insert(employee) != 1) {
            throw new IllegalStateException("员工创建失败");
        }
        return employee;
    }

    public boolean update(String employeeNo, FabricEmployee employee) {
        if (employeeMapper.findByEmployeeNo(employeeNo) == null) {
            return false;
        }
        employeeMapper.update(employeeNo, employee);
        return true;
    }

    public boolean logicDelete(String employeeNo) {
        return employeeMapper.logicDelete(employeeNo) == 1;
    }
}
