package org.jcwang.fabrictradebe.servier;

import java.util.List;

import org.jcwang.fabrictradebe.dao.FabricCustomerMapper;
import org.jcwang.fabrictradebe.dao.FabricEmployeeMapper;
import org.jcwang.fabrictradebe.model.FabricCustomer;
import org.jcwang.fabrictradebe.model.FabricEmployee;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FabricCustomerService {
    private final FabricCustomerMapper customerMapper;
    private final FabricEmployeeMapper employeeMapper;
    private final FabricNumberService numberService;

    public FabricCustomerService(
            FabricCustomerMapper customerMapper,
            FabricEmployeeMapper employeeMapper,
            FabricNumberService numberService) {
        this.customerMapper = customerMapper;
        this.employeeMapper = employeeMapper;
        this.numberService = numberService;
    }

    public List<FabricCustomer> findAll() {
        return customerMapper.findAll();
    }

    public FabricCustomer findByCustomerSystemNo(String customerSystemNo) {
        return customerMapper.findByCustomerSystemNo(customerSystemNo);
    }

    public String previewCustomerSystemNo() {
        return numberService.preview(
                "customer-system",
                "TWCS",
                customerMapper.findMaxSystemSequence("TWCS"));
    }

    @Transactional
    public FabricCustomer create(FabricCustomer customer) {
        validateCustomer(customer);
        validateEmployee(customer);
        customer.setCustomerSystemNo(numberService.reserve(
                "customer-system",
                "TWCS",
                customerMapper.findMaxSystemSequence("TWCS")));
        if (customerMapper.insert(customer) != 1) {
            throw new IllegalStateException("客户创建失败");
        }
        return customer;
    }

    public boolean update(String customerSystemNo, FabricCustomer customer) {
        if (customerMapper.findByCustomerSystemNo(customerSystemNo) == null) {
            return false;
        }
        validateCustomer(customer);
        validateEmployee(customer);
        return customerMapper.update(customerSystemNo, customer) == 1;
    }

    public boolean logicDelete(String customerSystemNo) {
        return customerMapper.logicDelete(customerSystemNo) == 1;
    }

    private static void validateCustomer(FabricCustomer customer) {
        if (customer.getCustomerNo() == null || customer.getCustomerNo().isBlank()
                || customer.getCustomerName() == null || customer.getCustomerName().isBlank()
                || customer.getEmployeeNo() == null || customer.getEmployeeNo().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "客户编号、客户名称和员工编号不能为空");
        }
    }

    private void validateEmployee(FabricCustomer customer) {
        FabricEmployee employee = employeeMapper.findByEmployeeNo(customer.getEmployeeNo());
        if (employee == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "员工编号不存在或已删除");
        }
        if (!"业务员".equals(employee.getEmployeeType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "客户关联员工必须是业务员类型");
        }
    }
}
