package com.example.singlehotel;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.List;
import java.util.ArrayList;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable pencarianRunnable;
    RecyclerView Tamu;
    ProgressBar progressBar;
    TextView Kosong;
    Button btnTambahTamu;

    TamuAdapt tamuAdapt;
    List<Tamu> listTamu;

    ApiService apiService;

    TextView TotalTamu;

    EditText CariTamu;
    String kataKunci = "";

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Tamu = findViewById(R.id.Tamu);
        progressBar = findViewById(R.id.progressBar);
        Kosong = findViewById(R.id.Kosong);
        btnTambahTamu = findViewById(R.id.btnTambahTamu);

        apiService = RetrofitClient.getApiService();

        listTamu = new ArrayList<>();

        TotalTamu = findViewById(R.id.TotalTamu);

        CariTamu = findViewById(R.id.CariTamu);

        tamuAdapt = new TamuAdapt(this, listTamu, new TamuAdapt.OnTamuClickListener(){
            @Override
            public void onEdit(Tamu tamu){
                tampilkanFormEdit(tamu);
            }

            @Override
            public void onHapus(Tamu tamu){
                konfirmasiHapus(tamu);
            }
        });

        Tamu.setLayoutManager(new LinearLayoutManager(this));
        Tamu.setAdapter(tamuAdapt);

        CariTamu.addTextChangedListener(new android.text.TextWatcher(){
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after){

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count){
                if (pencarianRunnable != null){
                    handler.removeCallbacks(pencarianRunnable);
                }

                kataKunci = s.toString();
                String keyword = s.toString();

                pencarianRunnable = () -> {
                    cariTamu(keyword);
                };

                handler.postDelayed(pencarianRunnable, 500);
            }

            @Override
            public void afterTextChanged(android.text.Editable s){

            }
        });

        btnTambahTamu.setOnClickListener(v -> tampilkanFormTambah());

        tampilkanDataTamu();
        tampilkanAgregatTamu();
    }

    private void tampilkanDataTamu() {
        progressBar.setVisibility(View.VISIBLE);
        Kosong.setVisibility(View.GONE);

        apiService.getTamu().enqueue(new Callback<List<Tamu>>() {
            @Override
            public void onResponse(Call<List<com.example.singlehotel.Tamu>> call, Response<List<Tamu>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null){

                    listTamu.clear();
                    listTamu.addAll(response.body());

                    tamuAdapt.notifyDataSetChanged();

                    if (listTamu.isEmpty()){
                        Kosong.setText("Belum ada data tamu.");
                        Kosong.setVisibility(View.VISIBLE);
                    } else {
                        Kosong.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Gagal mengambil data tamu : " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tamu>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Koneksi gagal : " + t.getMessage(),Toast.LENGTH_LONG).show();
            }
        });
    }

    private void tampilkanFormTambah(){
        tampilkanFormTamu(null);
    }

    private void tampilkanFormEdit(Tamu tamu){
        tampilkanFormTamu(tamu);
    }

    private void tampilkanFormTamu(Tamu tamu) {
        boolean modeEdit = tamu != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText inputId = new EditText(this);
        inputId.setHint("ID Tamu");

        EditText inputNIK = new EditText(this);
        inputNIK.setHint("NIK");
        inputNIK.setInputType(2);

        EditText inputNoHP = new EditText(this);
        inputNoHP.setHint("No Handphone");
        inputNoHP.setInputType(3);

        EditText inputNamaTamu = new EditText(this);
        inputNamaTamu.setHint("Nama Tamu");

        EditText inputEmail = new EditText(this);
        inputEmail.setHint("Email");
        inputEmail.setInputType(33);

        layout.addView(inputId);
        layout.addView(inputNIK);
        layout.addView(inputNoHP);
        layout.addView(inputNamaTamu);
        layout.addView(inputEmail);

        if (modeEdit){
            inputId.setText(tamu.getId_tamu());
            inputNIK.setText(tamu.getNik());
            inputNoHP.setText(tamu.getNo_hp());
            inputNamaTamu.setText(tamu.getNama_tamu());
            inputEmail.setText(tamu.getEmail());

            inputId.setEnabled(false);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Tambah Data Tamu")
                .setView(layout)
                .setPositiveButton("Simpan", null)
                .setNegativeButton("Batal", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {
                        String id = inputId.getText().toString().trim();
                        String nik = inputNIK.getText().toString().trim();
                        String noHP = inputNoHP.getText().toString().trim();
                        String nama = inputNamaTamu.getText().toString().trim();
                        String email = inputEmail.getText().toString().trim();

                        if (id.isEmpty() || nik.isEmpty() || noHP.isEmpty() || nama.isEmpty() || email.isEmpty()) {
                            Toast.makeText(MainActivity.this, "Seluruh data harus diisi!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (modeEdit){
                            updateDataTamu(id, nik, noHP, nama, email);
                        } else {
                            tambahDataTamu(id, nik, noHP, nama, email );
                        }

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    private void tambahDataTamu (String id, String nik, String noHP, String nama, String email){
        Tamu tamuBaru = new Tamu(id, nik, noHP, nama, email);

        apiService.createTamu(tamuBaru).enqueue(new Callback<Tamu>() {
            @Override
            public void onResponse(Call<Tamu> call, Response<Tamu> response) {
                if (response.isSuccessful()){
                    Toast.makeText(MainActivity.this, "Data tamu berhasil ditambahkan!", Toast.LENGTH_SHORT).show();

                    tampilkanDataTamu();
                    tampilkanAgregatTamu();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menambahkan data : " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Tamu> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Koneksi gagal : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateDataTamu(String id, String nik, String noHP, String nama, String email){
        Tamu tamuUpdate = new Tamu(id, nik, noHP, nama, email);

        apiService.updateTamu(id, tamuUpdate).enqueue(new Callback<Tamu>() {
            @Override
            public void onResponse(Call<Tamu> call, Response<Tamu> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Data tamu berhasil diperbarui!", Toast.LENGTH_SHORT).show();

                    tampilkanDataTamu();
                    tampilkanAgregatTamu();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal mengubah data : " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Tamu> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void konfirmasiHapus(Tamu tamu){
        new AlertDialog.Builder(this)
                .setTitle("Hapus Data Tamu")
                .setMessage("Yakin ingin menghapus data " + tamu.getNama_tamu() + "?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    hapusDataTamu(tamu.getId_tamu());
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapusDataTamu(String id) {
        apiService.deleteTamu(id).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()){
                    Toast.makeText(MainActivity.this, "Data tamu berhasil dihapus!", Toast.LENGTH_SHORT).show();

                    tampilkanDataTamu();
                    tampilkanAgregatTamu();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menghapus data: " + response.code(), Toast.LENGTH_SHORT).show();
                }


            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Koneksi gagal : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void tampilkanAgregatTamu(){
        apiService.getAgregatTamu().enqueue(new Callback<AgregatTamu>() {
            @Override
            public void onResponse(Call<AgregatTamu> call, Response<AgregatTamu> response) {
                if (response.isSuccessful() && response.body() != null){
                    int total = response.body().getTotal_tamu();

                    TotalTamu.setText("Total Tamu : " + total);
                } else {
                    Toast.makeText(MainActivity.this, "Gagal mengambil agregasi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AgregatTamu> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Koneksi agregasi gagal : " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cariTamu(String keyword){
       if (keyword.trim().isEmpty()){
           tampilkanDataTamu();
           return;
       }

        apiService.cariTamu(keyword).enqueue(new Callback<List<Tamu>>() {
            @Override
            public void onResponse(Call<List<Tamu>> call, Response<List<Tamu>> response) {
                if (response.isSuccessful() && response.body() != null){
                    listTamu.clear();
                    listTamu.addAll(response.body());

                    tamuAdapt.notifyDataSetChanged();

                    if (listTamu.isEmpty()){
                        Kosong.setText("Data tamu tidak ditemukan.");
                        Kosong.setVisibility(View.VISIBLE);
                    } else {
                        Kosong.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Pencarian gagal : " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tamu>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Koneksi gagal : " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}