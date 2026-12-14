package com.cloudpos.customerdisplaydemo.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.util.Log;
import android.util.Size;
import android.view.Display;
import android.view.MotionEvent;
import android.widget.Toast;

import com.cloudpos.DeviceException;
import com.cloudpos.POSTerminal;
import com.cloudpos.customerdisplay.CustomerDisplayDevice;
import com.cloudpos.customerdisplaydemo.R;
import com.cloudpos.sdk.util.SystemUtil;

public class MainActivity extends Activity {

    private static final String TAG = "MainActivity";
    private static final String PROP_CUSTOMER_DISPLAY = "ro.wp.hw.customerdisplay";

    // POSTerminal.getDevice returns the CustomerDisplayDeviceImpl instance
    private CustomerDisplayDevice device;

    // Presentation shown on a secondary display (native or Wizarpos cast)
    private CustomerDisplayPresentation presentation;

    // Regions of the four images on the customer display (origin at top-left, in pixels)
    private final Rect rectLike = new Rect();
    private final Rect rectDislike = new Rect();
    private final Rect rectSucceed = new Rect();
    private final Rect rectFailed = new Rect();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayManager displayManager = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        if (displayManager == null) {
            Log.e(TAG, "DisplayManager is not available.");
            return;
        }

        // 1) Native secondary display exists -> use it directly through a Presentation.
        Display[] nativePresentationDisplays =
                displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION);
        if (nativePresentationDisplays.length > 0) {
            Log.d(TAG, "Native presentation display found, use Presentation.");
            showPresentation(nativePresentationDisplays[0]);
            return;
        }

        // 2) No native secondary display. Continue only if the hardware property is configured.
        String prop = SystemUtil.getProperty(PROP_CUSTOMER_DISPLAY, "");
        Log.d(TAG, PROP_CUSTOMER_DISPLAY + " = " + prop);
        if (!isCustomerDisplayConfigured(prop)) {
            Log.d(TAG, "No customer display configured.");
            Toast.makeText(this, "No customer display available", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2a) Wizarpos casting logic: is there any secondary display (displayId != 0)?
        Display castDisplay = findSecondaryDisplay(displayManager.getDisplays());
        if (castDisplay != null) {
            Log.d(TAG, "Cast secondary display found, use Presentation.");
            showPresentation(castDisplay);
            return;
        }

        // 2b) No secondary display supported -> use the CustomerDisplayDevice SDK.
        Log.d(TAG, "No secondary display, use CustomerDisplayDevice.");
        useCustomerDisplayDevice();
    }

    private boolean isCustomerDisplayConfigured(String prop) {
        return prop != null && prop.length() >= 1 && !"none".equalsIgnoreCase(prop);
    }

    private Display findSecondaryDisplay(Display[] displays) {
        if (displays == null) {
            return null;
        }
        for (Display display : displays) {
            if (display.getDisplayId() != Display.DEFAULT_DISPLAY) {
                return display;
            }
        }
        return null;
    }

    private void showPresentation(Display display) {
        presentation = new CustomerDisplayPresentation(this, display);
        presentation.show();
    }

    private void useCustomerDisplayDevice() {
        device = (CustomerDisplayDevice) POSTerminal.getInstance(this)
                .getDevice(POSTerminal.DEVICE_NAME_CUSTOMER_DISPLAY);

        Bitmap likeBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_like);
        Bitmap dislikeBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_dislike);
        Bitmap succeedBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_succeed);
        Bitmap failedBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_failed);

        try {
            device.open();

            // First check the customer display size
            Size size = device.getSize();
            int screenWidth = size.getWidth();
            int screenHeight = size.getHeight();
            Log.d(TAG, "size: " + screenWidth + "x" + screenHeight);

            int imgWidth = likeBitmap.getWidth();
            int imgHeight = likeBitmap.getHeight();

            // Place the four images at the four corners of the customer display
            int left = 0;
            int top = 0;
            int right = screenWidth - imgWidth;
            int bottom = screenHeight - imgHeight;

            // Top-left
            device.displayImageOnCustomerScreen(false, left, top, imgWidth, imgHeight, likeBitmap);
            rectLike.set(left, top, left + imgWidth, top + imgHeight);

            // Top-right
            device.displayImageOnCustomerScreen(false, right, top, imgWidth, imgHeight, dislikeBitmap);
            rectDislike.set(right, top, right + imgWidth, top + imgHeight);

            // Bottom-left
            device.displayImageOnCustomerScreen(false, left, bottom, imgWidth, imgHeight, succeedBitmap);
            rectSucceed.set(left, bottom, left + imgWidth, bottom + imgHeight);

            // Bottom-right
            device.displayImageOnCustomerScreen(false, right, bottom, imgWidth, imgHeight, failedBitmap);
            rectFailed.set(right, bottom, right + imgWidth, bottom + imgHeight);

        } catch (DeviceException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        // Only the CustomerDisplayDevice path delivers its touch events here
        // (reported with a 10000 offset). Presentation clicks are handled by its own views.
        if (device != null && event.getAction() == MotionEvent.ACTION_UP) {
            // The customer display touch event reports coordinates with a 10000 offset;
            // subtract it so they match the rect coordinates.
            int x = (int) event.getX() - 10000;
            int y = (int) event.getY() - 10000;
            if (rectLike.contains(x, y)) {
                Toast.makeText(this, "Top-left: icon_like", Toast.LENGTH_SHORT).show();
            } else if (rectDislike.contains(x, y)) {
                Toast.makeText(this, "Top-right: icon_dislike", Toast.LENGTH_SHORT).show();
            } else if (rectSucceed.contains(x, y)) {
                Toast.makeText(this, "Bottom-left: icon_succeed", Toast.LENGTH_SHORT).show();
            } else if (rectFailed.contains(x, y)) {
                Toast.makeText(this, "Bottom-right: icon_failed", Toast.LENGTH_SHORT).show();
            }
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (presentation != null) {
            presentation.dismiss();
            presentation = null;
        }
        if (device != null) {
            try {
                device.close();
            } catch (DeviceException e) {
                e.printStackTrace();
            }
        }
    }
}
