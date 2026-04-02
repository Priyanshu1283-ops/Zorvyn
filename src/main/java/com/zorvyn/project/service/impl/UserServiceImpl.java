package com.zorvyn.project.service.impl;

import com.zorvyn.project.dto.request.UserUpdateRequest;
import com.zorvyn.project.dto.response.PagedResponse;
import com.zorvyn.project.dto.response.UserResponse;
import com.zorvyn.project.entity.User;
import com.zorvyn.project.exception.ResourceNotFoundException;
import com.zorvyn.project.mapper.UserMapper;
import com.zorvyn.project.repository.UserRepository;
import com.zorvyn.project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public PagedResponse<UserResponse> getAllUsers(Pageable pageable) {
        return PagedResponse.from(userRepository.findAll(pageable).map(userMapper::toResponse));
    }

    @Override
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findOrThrow(id));
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = findOrThrow(id);
        if (request.role() != null) user.setRole(request.role());
        if (request.status() != null) user.setStatus(request.status());
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.delete(findOrThrow(id));
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
