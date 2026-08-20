package com.example.gestorgastos;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TransaccionAdapter extends RecyclerView.Adapter<TransaccionAdapter.ViewHolder> {
    private List<Transaccion> lista;
    private Context context;

    public TransaccionAdapter(List<Transaccion> lista, Context context) {
        this.lista = lista;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaccion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaccion t = lista.get(position);
        holder.txtConcepto.setText(t.getConcepto());
        holder.txtTipo.setText(t.getTipo());

        if (t.getTipo() != null && t.getTipo().equalsIgnoreCase("Ingreso")) {
            holder.txtMonto.setTextColor(ContextCompat.getColor(context, R.color.ingreso));
            holder.txtMonto.setText("+ $" + t.getMonto());
            holder.imgIcon.setImageResource(R.drawable.ic_income);
            holder.imgIcon.setColorFilter(ContextCompat.getColor(context, R.color.ingreso));
            holder.iconContainer.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.ingreso_bg)));
        } else {
            holder.txtMonto.setTextColor(ContextCompat.getColor(context, R.color.gasto));
            holder.txtMonto.setText("- $" + t.getMonto());
            holder.imgIcon.setImageResource(R.drawable.ic_expense);
            holder.imgIcon.setColorFilter(ContextCompat.getColor(context, R.color.gasto));
            holder.iconContainer.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.gasto_bg)));
        }
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FormularioActivity.class);
            intent.putExtra("ID", t.getId());
            context.startActivity(intent);
        });


        holder.itemView.setOnLongClickListener(v -> {
            if (context instanceof MainActivity) {
                ((MainActivity) context).eliminarTransaccion(t.getId());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtConcepto, txtTipo, txtMonto;
        android.widget.ImageView imgIcon;
        android.view.View iconContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtConcepto = itemView.findViewById(R.id.txtConcepto);
            txtTipo = itemView.findViewById(R.id.txtTipo);
            txtMonto = itemView.findViewById(R.id.txtMonto);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            iconContainer = itemView.findViewById(R.id.iconContainer);
        }
    }
}