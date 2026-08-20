package com.example.gestorgastos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FormularioActivity extends AppCompatActivity {

    private TextInputEditText edtConcepto, edtMonto, edtTipo;
    private TextInputLayout layoutConcepto;
    private Button btnGuardar;
    private FirebaseFirestore db;
    private String idTransaccion = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        db = FirebaseFirestore.getInstance();

        edtConcepto = findViewById(R.id.edtConcepto);
        edtMonto = findViewById(R.id.edtMonto);
        edtTipo = findViewById(R.id.edtTipo);
        layoutConcepto = findViewById(R.id.layoutConcepto);
        btnGuardar = findViewById(R.id.btnGuardar);

        if (getIntent().hasExtra("ID")) {
            idTransaccion = getIntent().getStringExtra("ID");
        }

        edtConcepto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().length() < 3) {
                    layoutConcepto.setError("El concepto es muy corto");
                } else {
                    layoutConcepto.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnGuardar.setOnClickListener(v -> guardarDatos());
    }

    private void guardarDatos() {
        String concepto = edtConcepto.getText().toString().trim();
        String montoStr = edtMonto.getText().toString().trim();
        String tipo = edtTipo.getText().toString().trim();

        if (concepto.isEmpty() || montoStr.isEmpty() || tipo.isEmpty() || layoutConcepto.getError() != null) {
            Toast.makeText(this, "Llena todos los campos correctamente", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto = Double.parseDouble(montoStr);
        if (monto == 0) {
            Toast.makeText(this, "El monto no puede ser cero", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardar.setEnabled(false);
        btnGuardar.setText("Guardando...");

        Map<String, Object> transaccion = new HashMap<>();
        transaccion.put("concepto", concepto);
        transaccion.put("monto", monto);
        transaccion.put("tipo", tipo);

        if (idTransaccion == null) {
            db.collection("transacciones").add(transaccion)
                    .addOnSuccessListener(documentReference -> finish())
                    .addOnFailureListener(e -> {
                        btnGuardar.setEnabled(true);
                        btnGuardar.setText("Guardar Transaccion");
                    });
        } else {
            db.collection("transacciones").document(idTransaccion).update(transaccion)
                    .addOnSuccessListener(aVoid -> finish())
                    .addOnFailureListener(e -> {
                        btnGuardar.setEnabled(true);
                        btnGuardar.setText("Guardar Transaccion");
                    });
        }
    }
}