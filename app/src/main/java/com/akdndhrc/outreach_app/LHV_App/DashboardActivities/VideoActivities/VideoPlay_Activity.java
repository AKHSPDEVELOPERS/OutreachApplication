package com.akdndhrc.outreach_app.LHV_App.DashboardActivities.VideoActivities;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.akdndhrc.outreach_app.DefaultExceptionHandler;
import com.akdndhrc.outreach_app.R;


public class VideoPlay_Activity extends AppCompatActivity {
    Context ctx = VideoPlay_Activity.this;

    private static final String TAG1 = "PreprationStep1guest";
    private static final String SEEK_POSITION_KEY = "SEEK_POSITION_KEY";


    View mBottomLayout;
    View mVideoLayout;
    TextView mStart;

    private int mSeekPosition;
    private int cachedHeight;
    private boolean isFullscreen;
    public String fileName, filenameSDCard;


    //Shared Pref

    public String starting_time;
    public String ending_time;
    public String video_duration;


    public String time;
    public String ending;
    public String videoLink, videoLink2;
    public String category;
    public String seek;

    VideoView videoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);


        setContentView(R.layout.activity_video_play);
        // Enable fullscreen immersive mode
        hideSystemUI();

        Thread.setDefaultUncaughtExceptionHandler(new DefaultExceptionHandler(this,
                VideoPlay_Activity.class));

        videoView = findViewById(R.id.videoView);

        videoLink = getIntent().getExtras().getString("KeyVideoLink");

        fileName = Environment.getExternalStorageDirectory() + "/Outreach" + "/" + "Videos/" + videoLink;
        Uri videoUri = Uri.parse(fileName);
        // Set the video URI
        videoView.setVideoURI(videoUri);



        // Add MediaController for playback controls
        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        // Start playing the video
        videoView.start();
    }

    // Hide system UI for fullscreen
    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
}