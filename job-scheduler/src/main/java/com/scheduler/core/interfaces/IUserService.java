package com.scheduler.core.interfaces;

import com.scheduler.common.dto.RegisterRequest;
import com.scheduler.core.domain.User;

public interface IUserService {

    User registerUser(RegisterRequest request);
    User findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}