package com.example.daylightclock;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AlarmDao {
    @Query("SELECT * FROM alarm")
    List<Alarm> getAll();
    @Query("SELECT * FROM alarm WHERE uid IN (:alarmIds)")
    List<Alarm> loadAllByIds(int[] alarmIds);
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Alarm alarms);
    @Delete()
    void delete(Alarm alarm);
}
