package com.zorvyn.project.specification;

import com.zorvyn.project.entity.Transaction;
import com.zorvyn.project.enums.TransactionType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class TransactionSpec {

    private TransactionSpec() {}

    public static Specification<Transaction> filter(TransactionType type, String category,
                                                     LocalDate dateFrom, LocalDate dateTo) {
        Specification<Transaction> spec = (root, query, cb) -> cb.conjunction();
        if (type != null)
            spec = spec.and((root, query, cb) -> cb.equal(root.get("type"), type));
        if (category != null && !category.isBlank())
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("category")), category.toLowerCase()));
        if (dateFrom != null)
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), dateFrom));
        if (dateTo != null)
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("date"), dateTo));
        return spec;
    }
}
