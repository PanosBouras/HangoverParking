package com.example.hangoverparking;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.content.Intent;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import java.util.ArrayList;
import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private double lat;
    private double lng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map); // Σωστό layout με BottomNavigationView

        // Παίρνουμε συντεταγμένες από Intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            lat = extras.getDouble("lat");
            lng = extras.getDouble("lng");
        } else {
            Toast.makeText(this, "Δεν βρέθηκαν συντεταγμένες!", Toast.LENGTH_LONG).show();
            finish();
        }

        // Map Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // BottomNavigationView
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_map);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new android.content.Intent(MapActivity.this, MainActivity.class));
                finish();
                return true;
            }
            return item.getItemId() == R.id.nav_map;
        });

        // FloatingActionButton για embedded navigation
        FloatingActionButton btnRoute = findViewById(R.id.btn_route);
        btnRoute.setOnClickListener(v -> drawRoute(lat, lng)); // Προορισμός = parking
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        LatLng parking = new LatLng(lat, lng);
        mMap.addMarker(new MarkerOptions()
                .position(parking)
                .title("Το παρκαρισμένο όχημα")
                .icon(getResizedMarker(R.drawable.pimage, 48, 48)));;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(parking, 16f));
    }

    // --- Embedded Directions ---
/*
    private void drawRoute(double destLat, double destLng) {
        if (mMap == null) return;

        // Χρησιμοποιούμε την ίδια θέση ως origin για demo (μπορείς να πάρεις τρέχουσα τοποθεσία)
        double originLat = destLat;
        double originLng = destLng;
        String apiKey = "AIzaSyDv0U2dggnZbRRzalZ5bo5951CfuBNzcg8"; // Βάλε το δικό σου Google Maps API Key
        String url = " https://maps.googleapis.com/maps/api/directions/json?origin="
                + originLat + "," + originLng
                + "&destination=" + destLat + "," + destLng
                + "&mode=driving&key=" + apiKey;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray routes = response.getJSONArray("routes");
                        if (routes.length() > 0) {
                            JSONObject route = routes.getJSONObject(0);
                            JSONObject overviewPolyline = route.getJSONObject("overview_polyline");
                            String points = overviewPolyline.getString("points");

                            List<LatLng> decodedPoints = decodePoly(points);
                            PolylineOptions polylineOptions = new PolylineOptions()
                                    .addAll(decodedPoints)
                                    .color(Color.BLUE)
                                    .width(10);
                            mMap.addPolyline(polylineOptions);

                            // Κάμερα να περιλαμβάνει όλη τη διαδρομή
                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
                            for (LatLng point : decodedPoints) builder.include(point);
                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Σφάλμα κατά τη φόρτωση διαδρομής", Toast.LENGTH_SHORT).show()
        );
        queue.add(request);
    }

*/

    private void drawRoute(double destLat, double destLng) {
        Uri gmmIntentUri = Uri.parse(
                "google.navigation:q=" + destLat + "," + destLng + "&mode=w"
        );

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Δεν βρέθηκε το Google Maps", Toast.LENGTH_SHORT).show();
        }
    }
    // --- Decode Polyline ---
    private List<LatLng> decodePoly(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            LatLng p = new LatLng((double) lat / 1E5, (double) lng / 1E5);
            poly.add(p);
        }
        return poly;
    }

    private BitmapDescriptor getResizedMarker(int drawableId, int widthDp, int heightDp) {
        Bitmap imageBitmap = BitmapFactory.decodeResource(getResources(), drawableId);

        float density = getResources().getDisplayMetrics().density;
        int widthPx = (int) (widthDp * density);
        int heightPx = (int) (heightDp * density);

        Bitmap resizedBitmap = Bitmap.createScaledBitmap(
                imageBitmap,
                widthPx,
                heightPx,
                false
        );

        return BitmapDescriptorFactory.fromBitmap(resizedBitmap);
    }
}
