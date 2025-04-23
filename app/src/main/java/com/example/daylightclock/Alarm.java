package com.example.daylightclock;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Alarm {
    @PrimaryKey(autoGenerate = true)
    public int uid;
    @ColumnInfo(name = "alarm_date")
    public String date;

    public void setDate(String date) {
        this.date = date;
    }
}
