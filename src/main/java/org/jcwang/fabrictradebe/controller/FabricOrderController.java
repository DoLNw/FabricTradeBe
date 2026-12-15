package org.jcwang.fabrictradebe.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.jcwang.fabrictradebe.model.FabricOrder;
import org.jcwang.fabrictradebe.model.FabricOrderDetail;
import org.jcwang.fabrictradebe.model.FabricOrderItem;
import org.jcwang.fabrictradebe.servier.FabricOrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fabric-orders")
public class FabricOrderController {
    private final FabricOrderService orderService;

    public FabricOrderController(FabricOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<FabricOrder> findAll() {
        return orderService.findAll();
    }

    @GetMapping("/next-order-no")
    public Map<String, String> previewOrderNo(
            @RequestParam String productType,
            @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate orderDate) {
        return Map.of(
                "number",
                orderService.previewOrderNo(
                        productType,
                        orderDate == null ? LocalDate.now() : orderDate));
    }

    @GetMapping("/next-item-no")
    public ResponseEntity<Map<String, String>> previewItemNo(
            @RequestParam String orderNo) {
        String itemNo = orderService.previewItemNo(orderNo);
        return itemNo == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(Map.of("number", itemNo));
    }

    @GetMapping("/{orderNo}")
    public ResponseEntity<FabricOrderDetail> findByOrderNo(@PathVariable("orderNo") String orderNo) {
        FabricOrderDetail detail = orderService.findByOrderNo(orderNo);
        return detail == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(detail);
    }

    @PostMapping
    public ResponseEntity<FabricOrder> create(@RequestBody FabricOrder order) {
        FabricOrder createdOrder = orderService.create(order);
        return ResponseEntity.created(URI.create("/api/fabric-orders/" + createdOrder.getOrderNo()))
                .body(createdOrder);
    }

    @PutMapping("/{orderNo}")
    public ResponseEntity<Void> update(
            @PathVariable("orderNo") String orderNo,
            @RequestBody FabricOrder order) {
        return orderService.update(orderNo, order)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{orderNo}")
    public ResponseEntity<Void> logicDelete(@PathVariable("orderNo") String orderNo) {
        return orderService.logicDelete(orderNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{orderNo}/items")
    public ResponseEntity<List<FabricOrderItem>> findItems(@PathVariable("orderNo") String orderNo) {
        List<FabricOrderItem> items = orderService.findItems(orderNo);
        return items == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(items);
    }

    @GetMapping("/{orderNo}/items/{itemNo}")
    public ResponseEntity<FabricOrderItem> findItem(
            @PathVariable("orderNo") String orderNo,
            @PathVariable("itemNo") String itemNo) {
        FabricOrderItem item = orderService.findItem(orderNo, itemNo);
        return item == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(item);
    }

    @PostMapping("/{orderNo}/items")
    public ResponseEntity<FabricOrderItem> createItem(
            @PathVariable("orderNo") String orderNo,
            @RequestBody FabricOrderItem item) {
        FabricOrderItem createdItem = orderService.createItem(orderNo, item);
        if (createdItem == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.created(URI.create(
                "/api/fabric-orders/" + orderNo + "/items/" + createdItem.getItemNo()))
                .body(createdItem);
    }

    @PutMapping("/{orderNo}/items/{itemNo}")
    public ResponseEntity<Void> updateItem(
            @PathVariable("orderNo") String orderNo,
            @PathVariable("itemNo") String itemNo,
            @RequestBody FabricOrderItem item) {
        return orderService.updateItem(orderNo, itemNo, item)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{orderNo}/items/{itemNo}")
    public ResponseEntity<Void> logicDeleteItem(
            @PathVariable("orderNo") String orderNo,
            @PathVariable("itemNo") String itemNo) {
        return orderService.logicDeleteItem(orderNo, itemNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
