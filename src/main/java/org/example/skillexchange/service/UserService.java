package org.example.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.exception.NotFoundException;
import org.example.skillexchange.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
