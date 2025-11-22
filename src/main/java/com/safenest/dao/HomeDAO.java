package com.safenest.dao;

import com.safenest.model.Home;
import java.util.List;

public interface HomeDAO {
    Home create(Home home);
    Home findById(int homeId);
    List<Home> findByUserId(int userId);
    boolean update(Home home);
    boolean delete(int homeId);
}