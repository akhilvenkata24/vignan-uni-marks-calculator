package com.example.internalcalculator.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.internalcalculator.R;
import com.example.internalcalculator.model.Subject;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    private List<Subject> subjects = new ArrayList<>();
    private OnSubjectClickListener listener;

    public interface OnSubjectClickListener {
        void onEditClick(Subject subject);
        void onDeleteClick(Subject subject);
    }

    public void setOnSubjectClickListener(OnSubjectClickListener listener) {
        this.listener = listener;
    }

    public void setSubjects(List<Subject> subjects) {
        this.subjects = subjects;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        Subject subject = subjects.get(position);
        holder.textViewName.setText(subject.getName());
        holder.textViewMid1.setText(String.format(Locale.getDefault(), "%.2f / 60", subject.calculateMid1Total()));
        holder.textViewMid2.setText(String.format(Locale.getDefault(), "%.2f / 60", subject.calculateMid2Total()));
        holder.textViewAverage.setText(String.format(Locale.getDefault(), "%.2f", subject.calculateOverallTotal()));

        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(subject);
        });

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(subject);
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    static class SubjectViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewMid1, textViewMid2, textViewAverage;
        View buttonEdit, buttonDelete;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewSubjectName);
            textViewMid1 = itemView.findViewById(R.id.textViewMid1);
            textViewMid2 = itemView.findViewById(R.id.textViewMid2);
            textViewAverage = itemView.findViewById(R.id.textViewAverage);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
