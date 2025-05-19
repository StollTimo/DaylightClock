package com.example.daylightclock;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.LinkedList;

public class ListAdapter extends RecyclerView.Adapter<ListAdapter.Viewholder> {

    private LinkedList<Alarm> localDataSet;

    private final DaoInterface daoInterface;

    public static class Viewholder extends RecyclerView.ViewHolder{
        private final TextView textView;
        private final Button deleteButton;

        public Viewholder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
        public TextView getTextView() {
            return textView;
        }
        public Button getDeleteButton(){return deleteButton;}
    }

    public ListAdapter(LinkedList<Alarm> dataSet, DaoInterface daoInterface){
        localDataSet = dataSet;
        this.daoInterface = daoInterface;
    }

    public void setList(LinkedList<Alarm> dataSet){
        localDataSet = dataSet;
    }

    @NonNull
    @Override
    public Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.text_row_item, parent, false);
        return new Viewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Viewholder holder, int position) {
        holder.getTextView().setText(localDataSet.get(position).getAlarmDate());
        holder.getDeleteButton().setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                daoInterface.deleteAlarm(localDataSet.get(holder.getAdapterPosition()), holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return localDataSet.size();
    }
}
