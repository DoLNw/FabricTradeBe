package org.jcwang.fabrictradebe.servier;

import java.util.List;

import org.jcwang.fabrictradebe.dao.FabricCustomerMapper;
import org.jcwang.fabrictradebe.model.FabricCustomer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FabricCustomerService {
    private final FabricCustomerMapper customerMapper;
    private final FabricNumberService numberService;

    public FabricCustomerService(
            FabricCustomerMapper customerMapper,
            FabricNumberService numberService) {
        this.customerMapper = customerMapper;
        this.numberService = numberService;
    }

    public List<FabricCustomer> findAll() {
        return customerMapper.findAll();
    }

    public FabricCustomer findByCustomerNo(String customerNo) {
        return customerMapper.findByCustomerNo(customerNo);
    }

    public String previewCustomerNo() {
        return numberService.preview(
                "customer",
                "TWCS",
                customerMapper.findMaxCustomerSequence("TWCS"));
    }

    @Transactional
    public FabricCustomer create(FabricCustomer customer) {
        customer.setCustomerNo(numberService.reserve(
                "customer",
                "TWCS",
                customerMapper.findMaxCustomerSequence("TWCS")));
        if (customerMapper.insert(customer) != 1) {
            throw new IllegalStateException("客户创建失败");
        }
        return customer;
    }

    public boolean update(String customerNo, FabricCustomer customer) {
        if (customerMapper.findByCustomerNo(customerNo) == null) {
            return false;
        }
        customerMapper.update(customerNo, customer);
        return true;
    }

    public boolean logicDelete(String customerNo) {
        return customerMapper.logicDelete(customerNo) == 1;
    }
}
