package com.example.daylightclock;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentResultListener;
import androidx.fragment.app.FragmentTransaction;

import androidx.navigation.ui.AppBarConfiguration;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.daylightclock.databinding.ActivityMainBinding;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;
import java.util.Collections;

import java.util.Date;
import java.util.LinkedList;
import java.util.TimeZone;


public class MainActivity extends AppCompatActivity implements DaoInterface{

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;
    private int mStackLevel = 0;
    private FloatingActionButton addAlarmButton;
    private RecyclerView recyclerView;
    private ListAdapter listAdapter;
    private LinkedList<Alarm> alarmList = new LinkedList<Alarm>(Collections.singletonList(new Alarm()));
    private AlarmDao alarmDao;
    private AlarmManager alarmManager;

    @RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getSupportFragmentManager().setFragmentResultListener("time", this, new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                Alarm alarm = new Alarm();
                alarm.setAlarmDate(validateAlarmDate(result.getInt("alarmHour"), result.getInt("alarmMinute")).toString());
                alarmList.add(alarm);
                alarmDao.insert(alarm);
                updateAlarmList();

                //Show received alarm info
                Toast.makeText(MainActivity.this, "Set alarm: " + alarm.getAlarmDate(), Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, AlarmReceiver.class);
                PendingIntent pendingIntent = PendingIntent.getBroadcast(MainActivity.this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

                alarmManager = (AlarmManager)MainActivity.this.getSystemService(ALARM_SERVICE);
                alarmManager.setAlarmClock(new AlarmManager.AlarmClockInfo(dateToMillis(LocalDateTime.parse(alarm.getAlarmDate())), pendingIntent), pendingIntent);
            }
        });

        //TODO Database queries should not run on main thread, make async
        AppDatabase alarmDataBase = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "database-name").allowMainThreadQueries().build();
        alarmDao = alarmDataBase.alarmDao();
        alarmList = new LinkedList<>(alarmDao.getAll());
        addAlarmButton = findViewById(R.id.addAlarmButton);
        addAlarmButton.setOnClickListener(view -> showTimePickerDialog());

        recyclerView = findViewById(R.id.alarmList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(listAdapter = new ListAdapter(alarmList, this));

    }

    private LocalDateTime validateAlarmDate(int hour, int minute){
        //Check if provided date is in the past, if so advance by a day
        if (LocalDateTime.now().withHour(hour).withMinute(minute).isBefore(LocalDateTime.now())){
            return LocalDateTime.now().plusDays(1).withHour(hour).withMinute(minute).withSecond(0).withNano(0);
        }
        return LocalDateTime.now().withHour(hour).withMinute(minute).withSecond(0).withNano(0);
    }

    private long dateToMillis(LocalDateTime alarmDate){
        ZoneId zone = ZoneId.systemDefault();
        ZoneRules rules = zone.getRules();
        Instant instant = Instant.now();
        ZoneOffset offset = rules.getOffset( instant );

        if (alarmDate.getDayOfMonth() > LocalDateTime.now().getDayOfMonth())
            return alarmDate.toEpochSecond(offset)*1000 + 24*360000L;
        return alarmDate.toEpochSecond(offset)*1000;
    }

    private void updateAlarmList(){
        listAdapter.notifyItemChanged(alarmList.size());
    }

    public void showTimePickerDialog() {
        mStackLevel++;

        // DialogFragment.show() will take care of adding the fragment
        // in a transaction.  We also want to remove any currently showing
        // dialog, so make our own transaction and take care of that here.
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        Fragment prev = getSupportFragmentManager().findFragmentByTag("dialog");
        if (prev != null) {
            ft.remove(prev);
        }
        ft.addToBackStack(null);

        // Create and show the dialog.
        TimePickerFragment newTimePickerFragment = TimePickerFragment.newInstance("Test1", "Test2");
        newTimePickerFragment.show(ft, "dialog");
    }

    @Override
    public void deleteAlarm(Alarm alarm, int listPosition) {
        Toast.makeText(MainActivity.this, "Alarm " + alarm.getAlarmDate() + " deleted", Toast.LENGTH_SHORT).show();
        alarmDao.delete(alarm);
        alarmList.remove(listPosition);
        listAdapter.notifyItemRemoved(listPosition);
    }
}