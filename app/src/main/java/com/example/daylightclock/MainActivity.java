package com.example.daylightclock;

import android.os.Bundle;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentResultListener;
import androidx.fragment.app.FragmentTransaction;

import androidx.navigation.ui.AppBarConfiguration;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.daylightclock.databinding.ActivityMainBinding;


import java.util.Collections;

import java.util.LinkedList;


public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;
    private int mStackLevel = 0;
    private FloatingActionButton addAlarmButton;
    private RecyclerView recyclerView;
    private ListAdapter listAdapter;
    private LinkedList<Alarm> alarmList = new LinkedList<Alarm>(Collections.singletonList(new Alarm()));
    private AlarmDao alarmDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getSupportFragmentManager().setFragmentResultListener("time", this, new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                String StringResult = result.getString("bundleKey");
                Alarm alarm = new Alarm();
                alarm.setDate(StringResult);
                alarmList.add(alarm);
                alarmDao.insert(alarm);
                updateAlarmList();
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
        recyclerView.setAdapter(listAdapter = new ListAdapter(alarmList));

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
}