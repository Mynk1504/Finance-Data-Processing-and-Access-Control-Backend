package com.finance.system.controller;

import com.finance.system.config.AllowedRoles;
import com.finance.system.dto.FinancialRecordDto;
import com.finance.system.model.RecordType;
import com.finance.system.model.Role;
import com.finance.system.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {

    @Autowired
    private FinancialRecordService service;

    @AllowedRoles({Role.ADMIN})
    @PostMapping
    public ResponseEntity<FinancialRecordDto> createRecord(@Valid @RequestBody FinancialRecordDto dto) {
        return new ResponseEntity<>(service.createRecord(dto), HttpStatus.CREATED);
    }

    @AllowedRoles({Role.ADMIN, Role.ANALYST})
    @GetMapping("/{id}")
    public ResponseEntity<FinancialRecordDto> getRecord(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRecordById(id));
    }

    @AllowedRoles({Role.ADMIN, Role.ANALYST})
    @GetMapping
    public ResponseEntity<List<FinancialRecordDto>> getRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) RecordType type) {
        return ResponseEntity.ok(service.getRecords(startDate, endDate, category, type));
    }

    @AllowedRoles({Role.ADMIN})
    @PutMapping("/{id}")
    public ResponseEntity<FinancialRecordDto> updateRecord(@PathVariable Long id, @Valid @RequestBody FinancialRecordDto dto) {
        return ResponseEntity.ok(service.updateRecord(id, dto));
    }

    @AllowedRoles({Role.ADMIN})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        service.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
