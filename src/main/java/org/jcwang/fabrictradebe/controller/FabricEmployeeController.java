package org.jcwang.fabrictradebe.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.jcwang.fabrictradebe.model.FabricEmployee;
import org.jcwang.fabrictradebe.servier.FabricEmployeeService;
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
@RequestMapping("/api/fabric-employees")
public class FabricEmployeeController {
    private final FabricEmployeeService employeeService;

    public FabricEmployeeController(FabricEmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<FabricEmployee> findAll() {
        return employeeService.findAll();
    }

    @GetMapping("/next-no")
    public Map<String, String> previewEmployeeNo() {
        return Map.of("number", employeeService.previewEmployeeNo());
    }

    @GetMapping("/{employeeNo}")
    public ResponseEntity<FabricEmployee> findByEmployeeNo(
            @PathVariable("employeeNo") String employeeNo) {
        FabricEmployee employee = employeeService.findByEmployeeNo(employeeNo);
        return employee == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(employee);
    }

    @PostMapping
    public ResponseEntity<FabricEmployee> create(@RequestBody FabricEmployee employee) {
        FabricEmployee createdEmployee = employeeService.create(employee);
        return ResponseEntity.created(URI.create(
                "/api/fabric-employees/" + createdEmployee.getEmployeeNo()))
                .body(createdEmployee);
    }

    @PutMapping("/{employeeNo}")
    public ResponseEntity<Void> update(
            @PathVariable("employeeNo") String employeeNo,
            @RequestBody FabricEmployee employee) {
        return employeeService.update(employeeNo, employee)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{employeeNo}")
    public ResponseEntity<Void> logicDelete(
            @PathVariable("employeeNo") String employeeNo) {
        return employeeService.logicDelete(employeeNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
