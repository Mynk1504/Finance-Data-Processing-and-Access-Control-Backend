package com.finance.system.service;

import com.finance.system.dto.FinancialRecordDto;
import com.finance.system.exception.ResourceNotFoundException;
import com.finance.system.model.FinancialRecord;
import com.finance.system.model.RecordType;
import com.finance.system.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FinancialRecordService {

    @Autowired
    private FinancialRecordRepository repository;

    public FinancialRecordDto createRecord(FinancialRecordDto dto) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(dto.getAmount());
        record.setType(dto.getType());
        record.setCategory(dto.getCategory());
        record.setDate(dto.getDate());
        record.setDescription(dto.getDescription());

        FinancialRecord saved = repository.save(record);
        return mapToDto(saved);
    }

    public FinancialRecordDto updateRecord(Long id, FinancialRecordDto dto) {
        FinancialRecord record = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));

        record.setAmount(dto.getAmount());
        record.setType(dto.getType());
        record.setCategory(dto.getCategory());
        record.setDate(dto.getDate());
        record.setDescription(dto.getDescription());

        FinancialRecord updated = repository.save(record);
        return mapToDto(updated);
    }

    public FinancialRecordDto getRecordById(Long id) {
        FinancialRecord record = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));
        return mapToDto(record);
    }

    public void deleteRecord(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Record not found");
        }
        repository.deleteById(id);
    }

    public List<FinancialRecordDto> getRecords(LocalDate startDate, LocalDate endDate, String category, RecordType type) {
        Specification<FinancialRecord> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (startDate != null) predicates.add(cb.greaterThanOrEqualTo(root.get("date"), startDate));
            if (endDate != null) predicates.add(cb.lessThanOrEqualTo(root.get("date"), endDate));
            if (category != null && !category.isEmpty()) predicates.add(cb.equal(root.get("category"), category));
            if (type != null) predicates.add(cb.equal(root.get("type"), type));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return repository.findAll(spec).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public FinancialRecordDto mapToDto(FinancialRecord record) {
        FinancialRecordDto dto = new FinancialRecordDto();
        dto.setId(record.getId());
        dto.setAmount(record.getAmount());
        dto.setType(record.getType());
        dto.setCategory(record.getCategory());
        dto.setDate(record.getDate());
        dto.setDescription(record.getDescription());
        return dto;
    }
}
