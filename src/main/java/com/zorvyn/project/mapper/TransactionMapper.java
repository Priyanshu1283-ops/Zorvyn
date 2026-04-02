package com.zorvyn.project.mapper;

import com.zorvyn.project.dto.response.TransactionResponse;
import com.zorvyn.project.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "mapCreatedBy")
    TransactionResponse toResponse(Transaction transaction);

    @Named("mapCreatedBy")
    default String mapCreatedBy(com.zorvyn.project.entity.User user) {
        return user != null ? user.getUsername() : null;
    }
}
