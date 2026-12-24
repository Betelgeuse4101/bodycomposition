package com.example.bodycomposition;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bodycomposition.database.MeasurementEntity;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<MeasurementEntity> measurements;
    private final OnItemClickListener listener;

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

        DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
        holder.tvDate.setText(dateFormat.format(new Date(item.getTimestamp())));
        holder.tvName.setText(item.getName());
        holder.tvMetrics.setText(holder.itemView.getResources().getString(R.string.history_metrics,
                item.getBmi(), item.getFatPercentage(), item.getMusclePercentage()));

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return measurements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDate;
        final TextView tvName;
        final TextView tvMetrics;

        ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvName = itemView.findViewById(R.id.tvName);
            tvMetrics = itemView.findViewById(R.id.history_metrics);
        }
    }
}
