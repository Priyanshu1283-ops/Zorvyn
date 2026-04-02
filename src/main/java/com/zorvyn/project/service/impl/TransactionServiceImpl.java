package com.zorvyn.project.service.impl;

import com.zorvyn.project.dto.request.TransactionRequest;
import com.zorvyn.project.dto.response.PagedResponse;
import com.zorvyn.project.dto.response.TransactionResponse;
import com.zorvyn.project.entity.Transaction;
import com.zorvyn.project.entity.User;
import com.zorvyn.project.enums.TransactionType;
import com.zorvyn.project.exception.BadRequestException;
import com.zorvyn.project.exception.ResourceNotFoundException;
import com.zorvyn.project.mapper.TransactionMapper;
import com.zorvyn.project.repository.TransactionRepository;
import com.zorvyn.project.repository.UserRepository;
import com.zorvyn.project.service.TransactionService;
import com.zorvyn.project.specification.TransactionSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public TransactionResponse create(TransactionRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Transaction transaction = Transaction.builder()
                .amount(request.amount())
                .type(request.type())
                .category(request.category())
                .date(request.date())
                .notes(request.notes())
                .createdBy(user)
                .build();
        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    @Override
    public PagedResponse<TransactionResponse> getAll(TransactionType type, String category,
                                                      LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new BadRequestException("dateFrom must be before or equal to dateTo");
        }
        return PagedResponse.from(
                transactionRepository.findAll(TransactionSpec.filter(type, category, dateFrom, dateTo), pageable)
                        .map(transactionMapper::toResponse));
    }

    @Override
    public TransactionResponse getById(Long id) {
        return transactionMapper.toResponse(findOrThrow(id));
    }

    @Override
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = findOrThrow(id);
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setCategory(request.category());
        transaction.setDate(request.date());
        transaction.setNotes(request.notes());
        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    @Override
    public void delete(Long id) {
        Transaction transaction = findOrThrow(id);
        transaction.setDeletedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    private Transaction findOrThrow(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }
}
