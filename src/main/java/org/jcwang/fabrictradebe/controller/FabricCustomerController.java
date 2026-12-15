package org.jcwang.fabrictradebe.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.jcwang.fabrictradebe.model.FabricCustomer;
import org.jcwang.fabrictradebe.servier.FabricCustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fabric-customers")
public class FabricCustomerController {
    private final FabricCustomerService customerService;

    public FabricCustomerController(FabricCustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<FabricCustomer> findAll() {
        return customerService.findAll();
    }

    @GetMapping("/next-no")
    public Map<String, String> previewCustomerNo() {
        return Map.of("number", customerService.previewCustomerNo());
    }

    @GetMapping("/{customerNo}")
    public ResponseEntity<FabricCustomer> findByCustomerNo(
            @PathVariable("customerNo") String customerNo) {
        FabricCustomer customer = customerService.findByCustomerNo(customerNo);
        return customer == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(customer);
    }

    @PostMapping
    public ResponseEntity<FabricCustomer> create(@RequestBody FabricCustomer customer) {
        FabricCustomer createdCustomer = customerService.create(customer);
        return ResponseEntity.created(URI.create(
                "/api/fabric-customers/" + createdCustomer.getCustomerNo()))
                .body(createdCustomer);
    }

    @PutMapping("/{customerNo}")
    public ResponseEntity<Void> update(
            @PathVariable("customerNo") String customerNo,
            @RequestBody FabricCustomer customer) {
        return customerService.update(customerNo, customer)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{customerNo}")
    public ResponseEntity<Void> logicDelete(
            @PathVariable("customerNo") String customerNo) {
        return customerService.logicDelete(customerNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
