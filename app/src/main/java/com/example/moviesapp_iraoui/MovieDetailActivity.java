package com.example.moviesapp_iraoui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MovieDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MovieDetailActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final String TMDB_API_KEY = "80fa522bf899c23f656e712c4a62ea0b";
    private static final LatLng CINEMA_LOCATION = new LatLng(33.5896, -7.6035); // Casablanca

    private TextView descriptionTextView, nameTextView;
    private ImageView img;
    private Button playButton;
    private String trailerKey;
    private RequestQueue requestQueue;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        descriptionTextView = findViewById(R.id.Details);
        img                 = findViewById(R.id.imageview);
        nameTextView        = findViewById(R.id.textName);
        playButton          = findViewById(R.id.playButton);
        requestQueue        = Volley.newRequestQueue(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        int movieId = getIntent().getIntExtra("movieId", -1);
        if (movieId != -1) fetchMovieDetails(movieId);
        else descriptionTextView.setText("Impossible de charger le film.");

        playButton.setOnClickListener(v -> playTrailer());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    // ─── TMDB ─────────────────────────────────────────────────────────────────

    private void fetchMovieDetails(int movieId) {
        String detailsUrl = "https://api.themoviedb.org/3/movie/" + movieId
                + "?api_key=" + TMDB_API_KEY + "&language=fr-FR";
        String videosUrl  = "https://api.themoviedb.org/3/movie/" + movieId
                + "/videos?api_key=" + TMDB_API_KEY;

        JsonObjectRequest detailsRequest = new JsonObjectRequest(Request.Method.GET, detailsUrl, null,
                response -> {
                    try {
                        nameTextView.setText(response.getString("title"));
                        descriptionTextView.setText(
                                response.optString("overview", "Aucune description disponible."));
                        String poster = response.optString("poster_path", "");
                        if (!poster.isEmpty())
                            Glide.with(this)
                                    .load("https://image.tmdb.org/t/p/w500" + poster)
                                    .placeholder(android.R.drawable.ic_menu_gallery)
                                    .into(img);
                    } catch (JSONException e) { Log.e(TAG, e.getMessage()); }
                },
                error -> {
                    Log.e(TAG, "Erreur: " + error.getMessage());
                    descriptionTextView.setText("Échec du chargement.");
                });

        JsonObjectRequest videosRequest = new JsonObjectRequest(Request.Method.GET, videosUrl, null,
                response -> {
                    try {
                        JSONArray results = response.optJSONArray("results");
                        if (results != null) {
                            for (int i = 0; i < results.length(); i++) {
                                JSONObject video = results.getJSONObject(i);
                                if ("Trailer".equals(video.optString("type"))
                                        && "YouTube".equals(video.optString("site"))) {
                                    trailerKey = video.getString("key");
                                    break;
                                }
                            }
                        }
                    } catch (JSONException e) { Log.e(TAG, e.getMessage()); }
                },
                error -> Log.e(TAG, "Erreur vidéos: " + error.getMessage()));

        requestQueue.add(detailsRequest);
        requestQueue.add(videosRequest);
    }

    // ─── TRAILER ──────────────────────────────────────────────────────────────

    private void playTrailer() {
        if (trailerKey == null || trailerKey.isEmpty()) {
            Toast.makeText(this, "Trailer non disponible", Toast.LENGTH_SHORT).show();
            return;
        }
        // Ouvre dans VideoPlayer (WebView) en mode embed
        String trailerUrl = "https://www.youtube.com/embed/" + trailerKey;
        Intent intent = new Intent(this, VideoPlayer.class);
        intent.putExtra("videoUrl", trailerUrl);
        startActivity(intent);
    }

    // ─── MAPS ─────────────────────────────────────────────────────────────────

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.addMarker(new MarkerOptions()
                .position(CINEMA_LOCATION)
                .title("Cinéma")
                .snippet("Cinéma le plus proche"));

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            moveToCurrentLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14));
        }
    }

    private void moveToCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                                new LatLng(location.getLatitude(), location.getLongitude()), 15));
                    } else {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14));
                        Toast.makeText(this, "Activez le GPS pour votre position",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erreur localisation: " + e.getMessage());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(CINEMA_LOCATION, 14));
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && mMap != null) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
                moveToCurrentLocation();
            } else {
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }
}