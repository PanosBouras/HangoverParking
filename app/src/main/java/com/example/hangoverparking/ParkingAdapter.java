package com.example.hangoverparking;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class ParkingAdapter extends ArrayAdapter<Parking> {
    private Context mContext;
    private int mResource;

    public ParkingAdapter(@NonNull MainActivity context, int resource, @NonNull ArrayList<Parking> objects) {
        super(context, resource, objects);
        this.mContext = context;
        this.mResource = resource;
    }

    @NonNull
    @Override
    public View getView(int potition, @NonNull View convertView, @NonNull ViewGroup parent) {

        LayoutInflater layoutInflater = LayoutInflater.from(mContext);
        convertView = layoutInflater.inflate(mResource, parent, false);
        ImageView imageView = convertView.findViewById(R.id.image);
        TextView txtAddress = convertView.findViewById(R.id.txtAddress);
        TextView txtDate = convertView.findViewById(R.id.txtDate);
        TextView txtLat = convertView.findViewById(R.id.txtLat);
        TextView txtLng = convertView.findViewById(R.id.txtLng);

        imageView.setImageResource(getItem(potition).getImage());
        txtAddress.setText(getItem(potition).getAddress());
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss");
        String strDate = dateFormat.format(getItem(potition).getDate());
        txtDate.setText(strDate);
        txtLat.setText(String.valueOf(getItem(potition).getLat()));
        txtLng.setText(String.valueOf(getItem(potition).getLng()));

        return convertView;
    }
}
