package com.safenest.dao;

import com.safenest.model.User;
import java.util.List;

public interface UserDAO {
    User create(User user);
    User findById(int userId);
    User findByLoginId(String loginId);
    User findByEmail(String email);
    boolean update(User user);
    boolean delete(int userId);
    List<User> findAll();
}