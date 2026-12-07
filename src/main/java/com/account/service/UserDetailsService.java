package main.java.com.account.service;

import main.java.com.account.entity.User;

public interface UserDetailsService {

    User loadUserByUsername(String username);
}
