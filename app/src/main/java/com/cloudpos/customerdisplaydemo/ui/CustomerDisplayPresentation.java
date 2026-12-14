package com.cloudpos.customerdisplaydemo.ui;

import android.app.Presentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Display;
import android.widget.ImageView;
import android.widget.Toast;

import com.cloudpos.customerdisplaydemo.R;

/**
 * Presents the customer display content on a secondary {@link Display}
 * (either a native physical display or a Wizarpos cast display).
 */
public class CustomerDisplayPresentation extends Presentation {

    public CustomerDisplayPresentation(Context outerContext, Display display) {
        this(outerContext, display, R.style.Theme_CustomerDisplayDemo_Presentation);
    }

    public CustomerDisplayPresentation(Context outerContext, Display display, int theme) {
        super(outerContext, display, theme);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.presentation_customer_display);

        ImageView likeView = findViewById(R.id.iv_like);
        ImageView dislikeView = findViewById(R.id.iv_dislike);
        ImageView succeedView = findViewById(R.id.iv_succeed);
        ImageView failedView = findViewById(R.id.iv_failed);

        Bitmap likeBitmap = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.icon_like);
        Bitmap dislikeBitmap = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.icon_dislike);
        Bitmap succeedBitmap = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.icon_succeed);
        Bitmap failedBitmap = BitmapFactory.decodeResource(getContext().getResources(), R.drawable.icon_failed);

        likeView.setImageBitmap(likeBitmap);
        dislikeView.setImageBitmap(dislikeBitmap);
        succeedView.setImageBitmap(succeedBitmap);
        failedView.setImageBitmap(failedBitmap);

        likeView.setOnClickListener(v -> showToast("Top-left: icon_like"));
        dislikeView.setOnClickListener(v -> showToast("Top-right: icon_dislike"));
        succeedView.setOnClickListener(v -> showToast("Bottom-left: icon_succeed"));
        failedView.setOnClickListener(v -> showToast("Bottom-right: icon_failed"));
    }

    private void showToast(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }
}
