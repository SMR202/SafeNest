package com.safenest.dao;

import com.safenest.model.TestLog;
import java.util.List;

public interface TestLogDAO {
    TestLog create(TestLog testLog);

    TestLog findById(int testId);

    List<TestLog> findAll();

    List<TestLog> findByDeviceId(int deviceId);

    List<TestLog> findByUserId(int userId);

    boolean update(TestLog testLog);

    boolean delete(int testId);
}
