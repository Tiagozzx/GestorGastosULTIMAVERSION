package com.example.gestorgastos;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.TextView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAgregar;
    private TransaccionAdapter adapter;
    private List<Transaccion> listaTransacciones;
    private FirebaseFirestore db;
    private ListenerRegistration listener;

    private TextView txtBalanceTotal, txtTotalIngresos, txtTotalGastos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        listaTransacciones = new ArrayList<>();

        txtBalanceTotal = findViewById(R.id.txtBalanceTotal);
        txtTotalIngresos = findViewById(R.id.txtTotalIngresos);
        txtTotalGastos = findViewById(R.id.txtTotalGastos);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransaccionAdapter(listaTransacciones, this);
        recyclerView.setAdapter(adapter);

        fabAgregar = findViewById(R.id.fabAgregar);
        fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        listener = db.collection("transacciones").addSnapshotListener((value, error) -> {
            if (error != null) return;
            if (value != null) {
                listaTransacciones.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Transaccion t = doc.toObject(Transaccion.class);
                    if (t != null) {
                        t.setId(doc.getId());
                        listaTransacciones.add(t);
                    }
                }
                actualizarResumen();
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void actualizarResumen() {
        double ingresos = 0;
        double gastos = 0;
        for (Transaccion t : listaTransacciones) {
            if (t.getTipo() != null && t.getTipo().equalsIgnoreCase("Ingreso")) {
                ingresos += t.getMonto();
            } else {
                gastos += t.getMonto();
            }
        }
        double total = ingresos - gastos;
        txtBalanceTotal.setText("$" + String.format("%.2f", total));
        txtTotalIngresos.setText("$" + String.format("%.2f", ingresos));
        txtTotalGastos.setText("$" + String.format("%.2f", gastos));
    }

    public void eliminarTransaccion(String id) {
        db.collection("transacciones").document(id).delete();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (listener != null) {
            listener.remove();
        }
    }
}