package com.example.moviesapp_iraoui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private static final String TAG          = "MainActivity";
    private static final String TMDB_API_KEY = "80fa522bf899c23f656e712c4a62ea0b";
    private static final String BASE_URL     =
            "https://api.themoviedb.org/3/movie/popular";

    private RecyclerView    recyclerView;
    private MyMovieAdapter  myMovieAdapter;
    private EditText        searchEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchEditText = findViewById(R.id.editTextSearch);
        recyclerView   = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadMovies();

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (myMovieAdapter != null)
                    myMovieAdapter.getFilter().filter(s);
            }
        });
    }

    private void loadMovies() {
        String url = BASE_URL + "?api_key=" + TMDB_API_KEY + "&language=fr-FR";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");
                        MyMovieData[] movies = new MyMovieData[results.length()];
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject obj  = results.getJSONObject(i);
                            int    id       = obj.getInt("id");
                            String title    = obj.getString("title");
                            String date     = obj.optString("release_date", "");
                            String poster   = obj.optString("poster_path", "");
                            movies[i] = new MyMovieData(id, title, date, poster);
                        }
                        myMovieAdapter = new MyMovieAdapter(movies, this);
                        recyclerView.setAdapter(myMovieAdapter);
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON error: " + e.getMessage());
                    }
                },
                error -> Log.e(TAG, "Volley error: " + error.getMessage()));

        queue.add(request);
    }
}