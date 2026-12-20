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

    @GetMapping("/next-system-no")
    public Map<String, String> previewCustomerSystemNo() {
        return Map.of("customerSystemNo", customerService.previewCustomerSystemNo());
    }

    @GetMapping("/{customerSystemNo}")
    public ResponseEntity<FabricCustomer> findByCustomerSystemNo(
            @PathVariable("customerSystemNo") String customerSystemNo) {
        FabricCustomer customer = customerService.findByCustomerSystemNo(customerSystemNo);
        return customer == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(customer);
    }

    @PostMapping
    public ResponseEntity<FabricCustomer> create(@RequestBody FabricCustomer customer) {
        FabricCustomer createdCustomer = customerService.create(customer);
        return ResponseEntity.created(URI.create(
                "/api/fabric-customers/" + createdCustomer.getCustomerSystemNo()))
                .body(createdCustomer);
    }

    @PutMapping("/{customerSystemNo}")
    public ResponseEntity<Void> update(
            @PathVariable("customerSystemNo") String customerSystemNo,
            @RequestBody FabricCustomer customer) {
        return customerService.update(customerSystemNo, customer)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{customerSystemNo}")
    public ResponseEntity<Void> logicDelete(
            @PathVariable("customerSystemNo") String customerSystemNo) {
        return customerService.logicDelete(customerSystemNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
