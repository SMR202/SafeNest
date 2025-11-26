package com.safenest.dao;

import com.safenest.model.Zone;
import java.util.List;

public interface ZoneDAO {
    Zone create(Zone zone);
    Zone findById(int zoneId);
    List<Zone> findByHomeId(int homeId);
    boolean update(Zone zone);
    boolean delete(int zoneId);
}