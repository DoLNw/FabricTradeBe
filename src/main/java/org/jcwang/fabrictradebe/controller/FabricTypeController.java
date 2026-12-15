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

    @GetMapping("/next-no")
    public Map<String, String> previewFabricTypeNo() {
        return Map.of("number", fabricTypeService.previewFabricTypeNo());
    }

    @GetMapping("/{fabricTypeNo}")
    public ResponseEntity<FabricType> findByFabricTypeNo(
            @PathVariable("fabricTypeNo") String fabricTypeNo) {
        FabricType fabricType = fabricTypeService.findByFabricTypeNo(fabricTypeNo);
        return fabricType == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(fabricType);
    }

    @PostMapping
    public ResponseEntity<FabricType> create(@RequestBody FabricType fabricType) {
        FabricType createdFabricType = fabricTypeService.create(fabricType);
        return ResponseEntity.created(URI.create(
                "/api/fabric-types/" + createdFabricType.getFabricTypeNo()))
                .body(createdFabricType);
    }

    @PutMapping("/{fabricTypeNo}")
    public ResponseEntity<Void> update(
            @PathVariable("fabricTypeNo") String fabricTypeNo,
            @RequestBody FabricType fabricType) {
        return fabricTypeService.update(fabricTypeNo, fabricType)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{fabricTypeNo}")
    public ResponseEntity<Void> logicDelete(
            @PathVariable("fabricTypeNo") String fabricTypeNo) {
        return fabricTypeService.logicDelete(fabricTypeNo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
