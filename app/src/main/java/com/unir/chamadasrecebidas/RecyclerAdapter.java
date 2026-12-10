package com.unir.chamadasrecebidas;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerAdapter.MyViewHolder> {
    private final ArrayList<IncomingNumber> list;
    private final MainActivity activity;

    public RecyclerAdapter(ArrayList<IncomingNumber> list, MainActivity activity) {
        this.list = list;
        this.activity = activity;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_view, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        IncomingNumber item = list.get(position);
        Resources resources = holder.itemView.getResources();
        holder.txtName.setText(item.getName());
        holder.txtNumber.setText(item.getNumber());
        holder.txtCount.setText(resources.getQuantityString(R.plurals.call_count, item.getCount(), item.getCount()));
        holder.btnEdit.setContentDescription(resources.getString(R.string.edit_description, item.getNumber()));
        holder.btnDelete.setContentDescription(resources.getString(R.string.delete_description, item.getNumber()));
        holder.btnEdit.setOnClickListener(view -> activity.showEditDialog(item));
        holder.btnDelete.setOnClickListener(view -> activity.showDeleteDialog(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtNumber;
        final TextView txtCount;
        final Button btnEdit;
        final Button btnDelete;

        MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txt_name);
            txtNumber = itemView.findViewById(R.id.txt_number);
            txtCount = itemView.findViewById(R.id.txt_count);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
