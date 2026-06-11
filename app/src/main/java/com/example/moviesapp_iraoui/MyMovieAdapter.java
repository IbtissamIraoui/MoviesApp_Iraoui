package com.example.moviesapp_iraoui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MyMovieAdapter extends RecyclerView.Adapter<MyMovieAdapter.ViewHolder>
        implements Filterable {

    private final MyMovieData[] originalMovieData;
    private List<MyMovieData>   filteredMovieData;
    private final Context       context;

    public MyMovieAdapter(MyMovieData[] myMovieData, Context context) {
        this.originalMovieData = myMovieData;
        this.filteredMovieData = new ArrayList<>(Arrays.asList(myMovieData));
        this.context           = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_movie_item_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyMovieData movie = filteredMovieData.get(position);

        holder.textViewName.setText(movie.getMovieName());
        holder.textViewDate.setText(movie.getMovieDate());

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + movie.getMovieImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.movieImage);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MovieDetailActivity.class);
            intent.putExtra("movieId", movie.getMovieId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return filteredMovieData.size(); }

    // ─── ViewHolder ───────────────────────────────────────────────────────────

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView movieImage;
        TextView  textViewName, textViewDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            movieImage    = itemView.findViewById(R.id.imageview);
            textViewName  = itemView.findViewById(R.id.textName);
            textViewDate  = itemView.findViewById(R.id.textdate);
        }
    }

    // ─── Filter ───────────────────────────────────────────────────────────────

    @Override
    public Filter getFilter() { return movieFilter; }

    private final Filter movieFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<MyMovieData> result = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                result.addAll(Arrays.asList(originalMovieData));
            } else {
                String pattern = constraint.toString().toLowerCase().trim();
                for (MyMovieData m : originalMovieData) {
                    if (m.getMovieName().toLowerCase().contains(pattern))
                        result.add(m);
                }
            }
            FilterResults results = new FilterResults();
            results.values = result;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredMovieData.clear();
            //noinspection unchecked
            filteredMovieData.addAll((List<MyMovieData>) results.values);
            notifyDataSetChanged();
        }
    };
}