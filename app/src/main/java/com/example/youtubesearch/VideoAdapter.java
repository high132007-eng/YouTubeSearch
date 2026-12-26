package com.example.youtubesearch;

import android.content.Context;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class VideoAdapter extends
        RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private Context context;
    private ArrayList<Video> videos;

    public VideoAdapter(Context context, ArrayList<Video> videos) {
        this.context = context;
        this.videos = videos;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.video_item, parent, false);

        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull VideoViewHolder holder, int position) {

        Video video = videos.get(position);

        holder.tvTitle.setText(
                Html.fromHtml(video.getTitle(), Html.FROM_HTML_MODE_LEGACY));

        holder.tvDescription.setText(video.getDescription());
        holder.tvChannel.setText(video.getChannel());
        holder.tvTime.setText(video.getTime());

        Glide.with(context)
                .load(video.getImage())
                .into(holder.imgVideo);
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvDescription, tvChannel, tvTime;
        ImageView imgVideo;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvTime = itemView.findViewById(R.id.tvTime);
            imgVideo = itemView.findViewById(R.id.imgVideo);
        }
    }
}