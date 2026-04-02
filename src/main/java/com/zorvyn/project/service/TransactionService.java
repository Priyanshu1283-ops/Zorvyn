package com.zorvyn.project.service;

import com.zorvyn.project.dto.request.TransactionRequest;
import com.zorvyn.project.dto.response.PagedResponse;
import com.zorvyn.project.dto.response.TransactionResponse;
import com.zorvyn.project.enums.TransactionType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TransactionService {
    TransactionResponse create(TransactionRequest request, String username);
    PagedResponse<TransactionResponse> getAll(TransactionType type, String category,
                                              LocalDate dateFrom, LocalDate dateTo, Pageable pageable);
    TransactionResponse getById(Long id);
    TransactionResponse update(Long id, TransactionRequest request);
    void delete(Long id);
}
