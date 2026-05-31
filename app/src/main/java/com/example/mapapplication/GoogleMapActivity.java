package com.example.mapapplication;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class GoogleMapActivity extends AppCompatActivity {

    private MapView map;
    private RequestQueue requestQueue;
    // URL pour l'émulateur. Pour un téléphone réel, remplacer 10.0.2.2 par l'IP du PC
    private String showUrl = "http://10.0.2.2/map_project/getPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuration OSMDroid (doit être fait avant le setContentView)
        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("prefs", MODE_PRIVATE));

        setContentView(R.layout.activity_google_map);

        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);

        // Centre par défaut sur Marrakech
        GeoPoint startPoint = new GeoPoint(31.6295, -7.9811);
        map.getController().setZoom(15.0);
        map.getController().setCenter(startPoint);

        requestQueue = Volley.newRequestQueue(this);
        loadPositions();
    }

    private void loadPositions() {
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, showUrl, null,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONArray positions = response.getJSONArray("positions");
                            if (positions.length() == 0) {
                                Toast.makeText(GoogleMapActivity.this, "Aucune position en base", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            map.getOverlays().clear();
                            GeoPoint lastPoint = null;

                            for (int i = 0; i < positions.length(); i++) {
                                JSONObject pos = positions.getJSONObject(i);
                                double lat = pos.getDouble("latitude");
                                double lon = pos.getDouble("longitude");
                                String date = pos.optString("date", "N/A");

                                GeoPoint point = new GeoPoint(lat, lon);
                                Marker marker = new Marker(map);
                                marker.setPosition(point);
                                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                                marker.setTitle("Position " + (i + 1));
                                marker.setSnippet(date);
                                
                                map.getOverlays().add(marker);
                                lastPoint = point;
                            }

                            if (lastPoint != null) {
                                map.getController().setCenter(lastPoint);
                            }
                            
                            map.invalidate();
                            Toast.makeText(GoogleMapActivity.this, "Markers chargés : " + positions.length(), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(GoogleMapActivity.this, "Erreur serveur: " + response.optString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("GoogleMapActivity", "JSON Parsing error: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("GoogleMapActivity", "Volley Error: " + error.toString());
                    Toast.makeText(GoogleMapActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(jsonObjectRequest);
    }

    @Override
    public void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        map.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        map.onDetach();
    }
}