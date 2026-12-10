package com.example.singlehotel;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class TamuAdapt extends RecyclerView.Adapter<TamuAdapt.TamuViewHolder> {

    private List<Tamu> listTamu;
    private Activity activity;

    public interface OnTamuClickListener {
        void onEdit(Tamu tamu);
        void onHapus(Tamu tamu);
    }

    private OnTamuClickListener listener;

    public TamuAdapt(Activity activity, List<Tamu> listTamu, OnTamuClickListener listener){
        this.activity = activity;
        this.listTamu = listTamu;
        this.listener = listener;
    }

    @NonNull
    @Override
    public  TamuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tamu, parent, false);

        return new TamuViewHolder(view);
    }

    @Override
    public void onBindViewHolder (@NonNull TamuViewHolder holder, int position){
        Tamu tamu = listTamu.get(position);

        holder.NamaTamu.setText(tamu.getNama_tamu());
        holder.IDTamu.setText("ID : " + tamu.getId_tamu());
        holder.NIK.setText("NIK : " + tamu.getNik());
        holder.No_hp.setText("No HP : " + tamu.getNo_hp());
        holder.Email.setText("Email : " + tamu.getEmail());

       holder.btnEdit.setOnClickListener(v -> {
           if (listener != null){
               listener.onEdit(tamu);
           }
       });

       holder.btnHapus.setOnClickListener(v -> {
           if (listener != null){
               listener.onHapus(tamu);
           }
       });
    }

    @Override
    public int getItemCount(){
        return listTamu.size();
    }

    public static class TamuViewHolder extends RecyclerView.ViewHolder{
        TextView NamaTamu, IDTamu, NIK, No_hp, Email;
        Button btnEdit, btnHapus;

        public TamuViewHolder(@NonNull View itemView){
            super(itemView);

            NamaTamu = itemView.findViewById(R.id.NamaTamu);
            IDTamu = itemView.findViewById(R.id.IDTamu);
            NIK = itemView.findViewById(R.id.NIK);
            No_hp = itemView.findViewById(R.id.No_hp);
            Email = itemView.findViewById(R.id.Email);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }

}
