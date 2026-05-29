package com.example.bodycomposition;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bodycomposition.database.MeasurementEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<MeasurementEntity> measurements;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(MeasurementEntity measurement);
    }

    public HistoryAdapter(List<MeasurementEntity> measurements, OnItemClickListener listener) {
        this.measurements = measurements;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MeasurementEntity item = measurements.get(position);

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        String dateStr = sdf.format(new Date(item.getTimestamp()));

        String genderText = item.getGender().equals("M") ? "Мужчина" : "Женщина";

        holder.tvDate.setText(dateStr);
        holder.tvName.setText(item.getName() + ", " + item.getAge() + " лет • " + genderText);
        holder.tvBMI.setText(String.format("ИМТ: %.1f", item.getBmi()));
        holder.tvFat.setText(String.format("Жир: %.1f%%", item.getFatPercentage()));
        holder.tvMuscle.setText(String.format("Мышцы: %.1f%%", item.getMusclePercentage()));
        holder.tvBone.setText(String.format("Кости: %.1f%%", item.getBonePercentage()));

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return measurements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvName, tvBMI, tvFat, tvMuscle, tvBone;

        ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvName = itemView.findViewById(R.id.tvName);
            tvBMI = itemView.findViewById(R.id.tvBMI);
            tvFat = itemView.findViewById(R.id.tvFat);
            tvMuscle = itemView.findViewById(R.id.tvMuscle);
            tvBone = itemView.findViewById(R.id.tvBone);
        }
    }
}