package com.example.hangoverparking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayList<Parking> parkingList;
    private ParkingAdapter parkingAdapter;
    private LocationManager locationManager;
    private double lat, lng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        ImageButton parkingBTN = findViewById(R.id.parkingBTN);
        ImageButton clearBTN = findViewById(R.id.ClearBTN);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        DBHandler dbHandler = new DBHandler(MainActivity.this);

        // Έλεγχος permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }

        // Φόρτωσε τα parkings από τη βάση
        try {
            parkingList = dbHandler.getAllParkings();
        } catch (ParseException e) {
            parkingList = new ArrayList<>();
            e.printStackTrace();
        }

        parkingAdapter = new ParkingAdapter(this, R.layout.list_row, parkingList);
        listView.setAdapter(parkingAdapter);

        // Click σε parking
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Parking selected = parkingList.get(position);
            Intent intent = new Intent(MainActivity.this, MapActivity.class);
            intent.putExtra("lat", Double.parseDouble(selected.lat));
            intent.putExtra("lng", Double.parseDouble(selected.lng));
            startActivity(intent);
        });

        // Clear Button
        clearBTN.setOnClickListener(v -> {
            dbHandler.deleteAllParkings();
            parkingList.clear();
            parkingAdapter.notifyDataSetChanged();
            Toast.makeText(MainActivity.this, "Όλα τα parkings διαγράφηκαν", Toast.LENGTH_SHORT).show();
        });

        // Parking Button - Αποθήκευση τρέχουσας θέσης
        parkingBTN.setOnClickListener(v -> {
            if (lat != 0 && lng != 0) {
                Date date = new Date();
                setParkingValues(lat, lng, date, 1);

                try {
                    parkingList.clear();
                    parkingList.addAll(dbHandler.getAllParkings());
                    parkingAdapter.notifyDataSetChanged();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                String address =getAddresByLatLng(lat,lng);
                Toast.makeText(MainActivity.this, "Το όχημα είναι παρκαρισμένο στην οδό:"+"\n"+address, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(MainActivity.this, "Δεν έχει ληφθεί η τρέχουσα θέση", Toast.LENGTH_SHORT).show();
            }
        });

        // Bottom Navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_map) {
                if (!parkingList.isEmpty()) {
                    Parking first = parkingList.get(0);
                    Intent intent = new Intent(MainActivity.this, MapActivity.class);
                    intent.putExtra("lat", Double.parseDouble(first.lat));
                    intent.putExtra("lng", Double.parseDouble(first.lng));
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Δεν υπάρχουν αποθηκευμένα parkings", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            return item.getItemId() == R.id.nav_home;
        });

        // Λήψη θέσης
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 10, new LocationListener() {
                @Override
                public void onLocationChanged(Location location) {
                    lat = location.getLatitude();
                    lng = location.getLongitude();
                }

                @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
                @Override public void onProviderEnabled(String provider) {}
                @Override public void onProviderDisabled(String provider) {}
            });
        }
    }

    private void setParkingValues(double latitude, double longitude, Date date, int flg) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address addressObj = addresses.get(0);
                String address = addressObj.getAddressLine(0);
                String city = addressObj.getLocality();
                String state = addressObj.getAdminArea();
                String country = addressObj.getCountryName();
                String postalCode = addressObj.getPostalCode();

                DBHandler dbHandler = new DBHandler(MainActivity.this);
                dbHandler.addNewParking(address, latitude, longitude, city, state, country, postalCode, date, flg);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private String getAddresByLatLng(double latitude, double longitude){
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address addressObj = addresses.get(0);
            String address = addressObj.getAddressLine(0);
            return address;
            }
        }catch (IOException e){
            e.printStackTrace();
            return "";
        }
        return "";
    }
}
