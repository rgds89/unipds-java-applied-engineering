package com.unipds.roger.silva.events.api.service;

import com.unipds.roger.silva.events.api.dto.UserRequestDTO;
import com.unipds.roger.silva.events.api.exception.NotFoundException;
import com.unipds.roger.silva.events.api.model.User;
import com.unipds.roger.silva.events.api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements IUserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User addUser(UserRequestDTO dto) {
        String encodedPassword = passwordEncoder.encode(dto.userPassword());
        return userRepository.save(User.create(dto.name(), dto.email(), encodedPassword));
    }

    @Override
    @Transactional
    public User updateUser(UserRequestDTO dto, Long id) {
        User user = getUserById(id);
        String encodedPassword = passwordEncoder.encode(dto.userPassword());
        user.update(dto.name(), dto.email(), encodedPassword);
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException(String.format("User {0} not found", id)));
    }

    @Override
    public User getUserByName(String name) {
        return userRepository.findByName(name).orElseThrow(() -> new NotFoundException(String.format("User {0} not found", name)));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException(String.format("User {0} not found", email)));
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }
}
