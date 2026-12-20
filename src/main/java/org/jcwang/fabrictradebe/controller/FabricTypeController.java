package org.jcwang.fabrictradebe.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.jcwang.fabrictradebe.model.FabricType;
import org.jcwang.fabrictradebe.servier.FabricTypeService;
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
@RequestMapping("/api/fabric-types")
public class FabricTypeController {
    private final FabricTypeService fabricTypeService;

    public FabricTypeController(FabricTypeService fabricTypeService) {
        this.fabricTypeService = fabricTypeService;
    }

    @GetMapping
    public List<FabricType> findAll() {
        return fabricTypeService.findAll();
    }

    @GetMapping("/next-system-no")
    public Map<String, String> previewFabricTypeSystemNo() {
        return Map.of("fabricTypeSystemNo", fabricTypeService.previewFabricTypeSystemNo());
    }

    @GetMapping("/{fabricTypeSystemNo}")
    public ResponseEntity<FabricType> findByFabricTypeSystemNo(
            @PathVariable("fabricTypeSystemNo") String fabricTypeSystemNo) {
        FabricType fabricType = fabricTypeService.findByFabricTypeSystemNo(fabricTypeSystemNo);
        return fabricType == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(fabricType);
    }

    @PostMapping
    public ResponseEntity<FabricType> create(@RequestBody FabricType fabricType) {
        FabricType createdFabricType = fabricTypeService.create(fabricType);
        return ResponseEntity.created(URI.create(
                "/api/fabric-types/" + createdFabricType.getFabricTypeSystemNo()))
                .body(createdFabricType);
    }

    @PutMapping("/{fabricTypeSystemNo}")
    public ResponseEntity<Void> update(
            @PathVariable("fabricTypeSystemNo") String fabricTypeSystemNo,
            @RequestBody FabricType fabricType) {
        return fabricTypeService.update(fabricTypeSystemNo, fabricType)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{fabricTypeSystemNo}")
    public ResponseEntity<Void> logicDelete(
            @PathVariable("fabricTypeSystemNo") String fabricTypeSystemNo) {
        return fabricTypeService.logicDelete(fabricTypeSystemNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
