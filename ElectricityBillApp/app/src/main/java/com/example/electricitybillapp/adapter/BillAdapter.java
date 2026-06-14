package com.example.electricitybillapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.electricitybillapp.R;
import com.example.electricitybillapp.data.BillEntity;
import com.example.electricitybillapp.utils.BillCalculator;
import java.util.ArrayList;
import java.util.List;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.ViewHolder> {

    private List<BillEntity> billList = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(BillEntity bill);
    }

    public BillAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setBillList(List<BillEntity> bills) {
        this.billList = bills;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BillEntity bill = billList.get(position);
        holder.tvMonth.setText(bill.getMonth());
        holder.tvFinalCost.setText(BillCalculator.formatCurrency(bill.getFinalCost()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(bill);
            }
        });
    }

    @Override
    public int getItemCount() {
        return billList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonth, tvFinalCost;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonth = itemView.findViewById(R.id.tvMonth);
            tvFinalCost = itemView.findViewById(R.id.tvFinalCost);
        }
    }
}