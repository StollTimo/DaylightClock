package com.example.daylightclock;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Alarm {
    @PrimaryKey(autoGenerate = true)
    public int uid;
    @ColumnInfo(name = "alarm_date")
    public String alarmDate;

    public void setAlarmDate(String alarmDate) {
        this.alarmDate = alarmDate;
    }
    public String getAlarmDate(){
        return alarmDate;
    }
    public int getUid(){
        return uid;
    };
}
