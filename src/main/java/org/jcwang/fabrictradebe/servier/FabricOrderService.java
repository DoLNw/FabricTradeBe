package org.jcwang.fabrictradebe.servier;

import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.jcwang.fabrictradebe.dao.FabricCustomerMapper;
import org.jcwang.fabrictradebe.dao.FabricEmployeeMapper;
import org.jcwang.fabrictradebe.dao.FabricOrderItemMapper;
import org.jcwang.fabrictradebe.dao.FabricOrderMapper;
import org.jcwang.fabrictradebe.dao.FabricTypeMapper;
import org.jcwang.fabrictradebe.model.FabricCustomer;
import org.jcwang.fabrictradebe.model.FabricEmployee;
import org.jcwang.fabrictradebe.model.FabricOrder;
import org.jcwang.fabrictradebe.model.FabricOrderDetail;
import org.jcwang.fabrictradebe.model.FabricOrderItem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FabricOrderService {
    private static final DateTimeFormatter ORDER_DATE_FORMAT =
            DateTimeFormatter.BASIC_ISO_DATE;
    private final FabricOrderMapper orderMapper;
    private final FabricOrderItemMapper itemMapper;
    private final FabricNumberService numberService;
    private final FabricCustomerMapper customerMapper;
    private final FabricEmployeeMapper employeeMapper;
    private final FabricTypeMapper fabricTypeMapper;

    public FabricOrderService(
            FabricOrderMapper orderMapper,
            FabricOrderItemMapper itemMapper,
            FabricNumberService numberService,
            FabricCustomerMapper customerMapper,
            FabricEmployeeMapper employeeMapper,
            FabricTypeMapper fabricTypeMapper) {
        this.orderMapper = orderMapper;
        this.itemMapper = itemMapper;
        this.numberService = numberService;
        this.customerMapper = customerMapper;
        this.employeeMapper = employeeMapper;
        this.fabricTypeMapper = fabricTypeMapper;
    }

    public List<FabricOrder> findAll() {
        return orderMapper.findAll();
    }

    public String previewOrderNo(String productType, LocalDate orderDate) {
        String prefix = orderPrefix(productType) + orderDate.format(ORDER_DATE_FORMAT);
        String sequenceKey = "order:" + prefix;
        return numberService.preview(
                sequenceKey,
                prefix,
                orderMapper.findMaxOrderSequence(prefix));
    }

    public String previewItemNo(String orderNo) {
        FabricOrder order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            return null;
        }
        String prefix = itemPrefix(order.getProductType());
        return numberService.preview(
                "item:" + orderNo,
                prefix,
                itemMapper.findMaxItemSequence(orderNo, prefix));
    }

    public FabricOrderDetail findByOrderNo(String orderNo) {
        FabricOrder order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            return null;
        }
        return new FabricOrderDetail(order, itemMapper.findByOrderNo(orderNo));
    }

    @Transactional
    public FabricOrder create(FabricOrder order) {
        if (order.getProductType() == null) {
            order.setProductType("0");
        }
        validateReferences(order);
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDate.now());
        }
        String prefix = orderPrefix(order.getProductType())
                + order.getOrderDate().format(ORDER_DATE_FORMAT);
        order.setOrderNo(numberService.reserve(
                "order:" + prefix,
                prefix,
                orderMapper.findMaxOrderSequence(prefix)));
        if (order.getCurrency() == null) {
            order.setCurrency("CNY");
        }
        if (orderMapper.insert(order) != 1) {
            throw new IllegalStateException("订单创建失败");
        }
        return order;
    }

    public boolean update(String orderNo, FabricOrder order) {
        if (orderMapper.findByOrderNo(orderNo) == null) {
            return false;
        }
        validateReferences(order);
        order.setOrderNo(orderNo);
        orderMapper.update(orderNo, order);
        return true;
    }

    @Transactional
    public boolean logicDelete(String orderNo) {
        if (orderMapper.logicDelete(orderNo) != 1) {
            return false;
        }
        itemMapper.logicDeleteByOrderNo(orderNo);
        return true;
    }

    public List<FabricOrderItem> findItems(String orderNo) {
        if (orderMapper.findByOrderNo(orderNo) == null) {
            return null;
        }
        return itemMapper.findByOrderNo(orderNo);
    }

    public FabricOrderItem findItem(String orderNo, String itemNo) {
        if (orderMapper.findByOrderNo(orderNo) == null) {
            return null;
        }
        return itemMapper.findByOrderNoAndItemNo(orderNo, itemNo);
    }

    @Transactional
    public FabricOrderItem createItem(String orderNo, FabricOrderItem item) {
        FabricOrder order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            return null;
        }
        String prefix = itemPrefix(order.getProductType());
        item.setItemNo(numberService.reserve(
                "item:" + orderNo,
                prefix,
                itemMapper.findMaxItemSequence(orderNo, prefix)));
        item.setOrderNo(orderNo);
        if (itemMapper.insert(item) != 1) {
            throw new IllegalStateException("订单明细创建失败");
        }
        return item;
    }

    public boolean updateItem(String orderNo, String itemNo, FabricOrderItem item) {
        if (findItem(orderNo, itemNo) == null) {
            return false;
        }
        itemMapper.update(orderNo, itemNo, item);
        return true;
    }

    public boolean logicDeleteItem(String orderNo, String itemNo) {
        if (orderMapper.findByOrderNo(orderNo) == null) {
            return false;
        }
        return itemMapper.logicDelete(orderNo, itemNo) == 1;
    }

    private void validateReferences(FabricOrder order) {
        if (order.getCustomerSystemNo() != null) {
            FabricCustomer customer =
                    customerMapper.findByCustomerSystemNo(order.getCustomerSystemNo());
            if (customer == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "客户系统编号不存在或已删除");
            }
            order.setEmployeeNo(customer.getEmployeeNo());
        }
        if (order.getEmployeeNo() != null) {
            FabricEmployee employee = employeeMapper.findByEmployeeNo(order.getEmployeeNo());
            if (employee == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "员工编号不存在或已删除");
            }
            if (!"业务员".equals(employee.getEmployeeType())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "订单业务员必须是业务员类型");
            }
        }
        if (order.getFabricTypeSystemNo() != null
                && !fabricTypeMapper.existsActiveByFabricTypeSystemNo(order.getFabricTypeSystemNo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "布种系统编号不存在或已删除");
        }
    }

    private static String orderPrefix(String productType) {
        if ("0".equals(productType)) {
            return "TWRS";
        }
        if ("1".equals(productType)) {
            return "TWYH";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "产品类型必须是 0（染色）或 1（印花）");
    }

    private static String itemPrefix(String productType) {
        if ("0".equals(productType)) {
            return "RS";
        }
        if ("1".equals(productType)) {
            return "YH";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "产品类型必须是 0（染色）或 1（印花）");
    }
}
