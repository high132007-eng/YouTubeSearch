package com.example.youtubesearch;

import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etSearch;
    Button btnSearch;
    RecyclerView recyclerView;
    ProgressBar progressBar;
    TextView tvMessage;
    Spinner spinnerSort;

    ArrayList<Video> videos;
    VideoAdapter adapter;
    SearchTask task;

    String API_KEY = BuildConfig.API_KEY;

    String[] sortNames = {
            "Relevance",
            "View Count",
            "Rating"
    };

    String[] sortValues = {
            "relevance",
            "viewCount",
            "rating"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvMessage = findViewById(R.id.tvMessage);
        spinnerSort = findViewById(R.id.spinnerSort);

        videos = new ArrayList<>();

        adapter = new VideoAdapter(this, videos);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerView.setAdapter(adapter);

        ArrayAdapter<String> sortAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        sortNames);

        sortAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerSort.setAdapter(sortAdapter);

        btnSearch.setOnClickListener(v -> {

            String query = etSearch.getText().toString().trim();

            if (query.isEmpty()) {

                etSearch.setError("Enter a search term");
                etSearch.requestFocus();
                return;
            }

            if (API_KEY.isEmpty()) {

                tvMessage.setText("Missing API Key");
                tvMessage.setVisibility(View.VISIBLE);
                return;
            }

            int position = spinnerSort.getSelectedItemPosition();

            String order = sortValues[position];

            task = new SearchTask();
            task.execute(query, order);
        });
    }

    private class SearchTask extends
            AsyncTask<String, Void, ArrayList<Video>> {

        String error = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            progressBar.setVisibility(View.VISIBLE);
            tvMessage.setVisibility(View.GONE);
            btnSearch.setEnabled(false);
            spinnerSort.setEnabled(false);

            videos.clear();
            adapter.notifyDataSetChanged();
        }

        @Override
        protected ArrayList<Video> doInBackground(String... strings) {

            ArrayList<Video> result = new ArrayList<>();

            HttpURLConnection connection = null;

            try {

                String query = strings[0];
                String order = strings[1];

                String link =
                        "https://www.googleapis.com/youtube/v3/search"
                                + "?part=snippet"
                                + "&type=video"
                                + "&q=" + Uri.encode(query)
                                + "&maxResults=10"
                                + "&order=" + order
                                + "&key=" + API_KEY;

                URL url = new URL(link);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);

                int code = connection.getResponseCode();

                if (code == 400 || code == 401) {

                    error = "Invalid API Key or request";
                    return result;
                }

                if (code == 403 || code == 429) {

                    error = "API access denied or quota exceeded";
                    return result;
                }

                if (code != 200) {

                    error = "Server error";
                    return result;
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                connection.getInputStream(), "UTF-8"));

                StringBuilder builder = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }

                reader.close();

                JSONObject jsonObject =
                        new JSONObject(builder.toString());

                JSONArray items =
                        jsonObject.getJSONArray("items");

                for (int i = 0; i < items.length(); i++) {

                    JSONObject item = items.getJSONObject(i);

                    JSONObject snippet =
                            item.getJSONObject("snippet");

                    String title =
                            snippet.getString("title");

                    String description =
                            snippet.optString("description");

                    String channel =
                            snippet.getString("channelTitle");

                    String time =
                            snippet.getString("publishedAt")
                                    .replace("T", " ")
                                    .replace("Z", " UTC");

                    JSONObject thumbnails =
                            snippet.getJSONObject("thumbnails");

                    String size = thumbnails.has("medium")
                            ? "medium" : "default";

                    String image = thumbnails
                            .getJSONObject(size)
                            .getString("url");

                    Video video = new Video(
                            title,
                            description,
                            channel,
                            time,
                            image);

                    result.add(video);
                }

            } catch (IOException e) {

                error = "Check your internet connection";

            } catch (Exception e) {

                error = "Error loading videos";

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

            return result;
        }

        @Override
        protected void onPostExecute(ArrayList<Video> result) {
            super.onPostExecute(result);

            progressBar.setVisibility(View.GONE);
            btnSearch.setEnabled(true);
            spinnerSort.setEnabled(true);

            if (!error.isEmpty()) {

                tvMessage.setText(error);
                tvMessage.setVisibility(View.VISIBLE);

            } else if (result.isEmpty()) {

                tvMessage.setText("No results found");
                tvMessage.setVisibility(View.VISIBLE);

            } else {

                videos.addAll(result);
                adapter.notifyDataSetChanged();
                recyclerView.scrollToPosition(0);
            }
        }
    }

    @Override
    protected void onDestroy() {

        if (task != null) {
            task.cancel(true);
        }

        super.onDestroy();
    }
}