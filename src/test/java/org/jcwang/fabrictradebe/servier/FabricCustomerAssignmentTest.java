package org.jcwang.fabrictradebe.servier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.jcwang.fabrictradebe.dao.FabricCustomerMapper;
import org.jcwang.fabrictradebe.dao.FabricEmployeeMapper;
import org.jcwang.fabrictradebe.dao.FabricOrderItemMapper;
import org.jcwang.fabrictradebe.dao.FabricOrderMapper;
import org.jcwang.fabrictradebe.dao.FabricTypeMapper;
import org.jcwang.fabrictradebe.model.FabricCustomer;
import org.jcwang.fabrictradebe.model.FabricEmployee;
import org.jcwang.fabrictradebe.model.FabricOrder;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class FabricCustomerAssignmentTest {
    @Test
    void customerCannotBeAssignedToNonSalesEmployee() {
        FabricCustomerMapper customerMapper = mock(FabricCustomerMapper.class);
        FabricEmployeeMapper employeeMapper = mock(FabricEmployeeMapper.class);
        FabricEmployee employee = new FabricEmployee();
        employee.setEmployeeNo("TWYG0001");
        employee.setEmployeeType("生产跟单");
        when(employeeMapper.findByEmployeeNo("TWYG0001")).thenReturn(employee);

        FabricCustomer customer = new FabricCustomer();
        customer.setCustomerNo("C001");
        customer.setCustomerName("客户");
        customer.setEmployeeNo("TWYG0001");

        FabricCustomerService service =
                new FabricCustomerService(
                        customerMapper, employeeMapper, mock(FabricNumberService.class));

        assertThrows(ResponseStatusException.class, () -> service.create(customer));
    }

    @Test
    void orderUsesSalesEmployeeAssignedToSelectedCustomer() {
        FabricOrderMapper orderMapper = mock(FabricOrderMapper.class);
        FabricOrderItemMapper itemMapper = mock(FabricOrderItemMapper.class);
        FabricNumberService numberService = mock(FabricNumberService.class);
        FabricCustomerMapper customerMapper = mock(FabricCustomerMapper.class);
        FabricEmployeeMapper employeeMapper = mock(FabricEmployeeMapper.class);
        FabricTypeMapper fabricTypeMapper = mock(FabricTypeMapper.class);

        FabricCustomer customer = new FabricCustomer();
        customer.setCustomerSystemNo("CS001");
        customer.setEmployeeNo("TWYG0001");
        when(customerMapper.findByCustomerSystemNo("CS001")).thenReturn(customer);

        FabricEmployee employee = new FabricEmployee();
        employee.setEmployeeNo("TWYG0001");
        employee.setEmployeeType("业务员");
        when(employeeMapper.findByEmployeeNo("TWYG0001")).thenReturn(employee);
        when(orderMapper.findMaxOrderSequence(anyString())).thenReturn(0L);
        when(numberService.reserve(anyString(), anyString(), anyLong()))
                .thenReturn("TWRS202612200001");
        when(orderMapper.insert(any(FabricOrder.class))).thenReturn(1);

        FabricOrder order = new FabricOrder();
        order.setProductType("0");
        order.setCustomerSystemNo("CS001");

        FabricOrderService service =
                new FabricOrderService(
                        orderMapper,
                        itemMapper,
                        numberService,
                        customerMapper,
                        employeeMapper,
                        fabricTypeMapper);

        FabricOrder createdOrder = service.create(order);

        assertEquals("TWYG0001", createdOrder.getEmployeeNo());
        verify(orderMapper).insert(order);
    }
}
