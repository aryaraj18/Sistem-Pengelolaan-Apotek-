package com.account.service;

import com.account.entity.User;

public interface UserDetailsService {

    User loadUserByUsername(String username);
}
