/*
 * Copyright (c) 2026 Adam Chen
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.adam.app.demoset.utils;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.annotation.WorkerThread;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.adam.app.demoset.R;
import com.orhanobut.logger.AndroidLogAdapter;
import com.orhanobut.logger.FormatStrategy;
import com.orhanobut.logger.Logger;
import com.orhanobut.logger.PrettyFormatStrategy;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public abstract class Utils {

    public static volatile String sImagePath;

    /**
     * Sends an internal broadcast to update the data transfer status.
     * Shared by background services.
     */
    public static void sendTransferUpdate(Context context, int progress, String status) {
        if (context == null) return;
        Intent intent = new Intent(DemoAppConstants.ACTION_TRANSFER_UPDATE);
        intent.putExtra(DemoAppConstants.KEY_PROGRESS, progress);
        intent.putExtra(DemoAppConstants.KEY_STATUS, status);
        intent.setPackage(context.getPackageName());
        context.getApplicationContext().sendBroadcast(intent);
    }

    // reference: https://github.com/orhanobut/logger/tree/master
    static {
        FormatStrategy formatStrategy = PrettyFormatStrategy.newBuilder().
                tag(DemoAppConstants.TAG_DEMO_SET).
                build();
        Logger.addLogAdapter(new AndroidLogAdapter(formatStrategy));
    }

    public static void info(String tag, String str) {
        Log.i(DemoAppConstants.TAG_DEMO_SET, tag + ": " + str);
    }

    public static void error(String tag, String str) {
        Log.e(DemoAppConstants.TAG_DEMO_SET, tag + ": " + str);
    }

    public static void info(Object obj, String str) {
        Log.i(DemoAppConstants.TAG_DEMO_SET, obj.getClass().getSimpleName() + ": " + str);
        //Logger.i(obj.getClass().getSimpleName() + ": " + str);
    }

    public static void info(Class<?> clazz, String str) {
        Log.i(DemoAppConstants.TAG_DEMO_SET, clazz.getSimpleName() + ": " + str);
        //Logger.i(clazz.getSimpleName() + ": " + str);
    }

    public static void error(Object obj, String str) {
        Log.e(DemoAppConstants.TAG_DEMO_SET, obj.getClass().getSimpleName() + ": " + str);
        //Logger.e(obj.getClass().getSimpleName() + ": " + str);
    }

    public static void log(String tag, String msg) {
        Log.i(DemoAppConstants.TAG_DEMO_SET, tag + ": " + msg);
    }


    /**
     * When the activity use this method, it must override onRequestPermissionsResult method that
     * would receive the response of the client request permission.
     *
     * @param context
     * @param permission
     * @param requestcode
     * @return
     */
    public static boolean askPermission(final Activity context, @NonNull final String permission, final int requestcode) {
        info(Utils.class, "[askPermission] +++");
        // check permission state
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            info(Utils.class, "permission granted!!!");
            info(Utils.class, "[askPermission] xxx");
            return true;
        }

        // request permission
        if (ActivityCompat.shouldShowRequestPermissionRationale(context,
                permission)) {
            info(Utils.class, "should show request dialog!!!");
            // show Alert dialog
            AlertDialog.Builder builder = buildAlertDialog(context, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    ActivityCompat.requestPermissions(context,
                            new String[]{permission},
                            requestcode);
                }
            });
            builder.create().show();
        } else {
            info(Utils.class, "do not need to show request dialog!!!");
            ActivityCompat.requestPermissions(context,
                    new String[]{permission},
                    requestcode);
        }

        info(Utils.class, "[askPermission] xxx");
        return false;
    }

    public static boolean askPermission(final Activity context, @NonNull final String[] permissions, final int requestcode) {
        Utils.info(Utils.class, "askPermission enter");
        boolean ret = false;
        int allowNum = 0;
        boolean showDlg = false;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context,
                    permission)
                    != PackageManager.PERMISSION_GRANTED) {

                if (ActivityCompat.shouldShowRequestPermissionRationale(context,
                        permission)) {
                    showDlg = true;
                    break;
                }
            } else {
                allowNum++;
            }
        }

        if (allowNum == permissions.length) {
            // Permission granted
            ret = true;
        } else {
            if (showDlg) {

                AlertDialog.Builder builder = buildAlertDialog(context, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ActivityCompat.requestPermissions(context,
                                permissions,
                                requestcode);
                    }
                });

                builder.create().show();
            } else {
                ActivityCompat.requestPermissions(context,
                        permissions,
                        requestcode);
            }

        }
        Utils.info(Utils.class, "ret = " + ret);

        return ret;
    }

    private static AlertDialog.Builder buildAlertDialog(Context context, DialogInterface.OnClickListener listener) {
        StringBuilder stb = new StringBuilder();
        stb.append("Please press ok to request permission again.\n");
        stb.append("Important: Do not ask permission again if you still press not allow.\n");
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Rational permission request");
        builder.setMessage(stb.toString());
        builder.setCancelable(false);
        builder.setPositiveButton("ok", listener);

        return builder;
    }


    /**
     * There must be create receiver in the owner activity and show snack info
     *
     * @param context
     * @param message
     */
    public static void showSnackBar(Context context, String message) {
        // log
        Utils.info(Utils.class, "showSnackBar enter");

        Intent intent = new Intent(DemoAppConstants.ACTION_SHOW_SNACKBAR);
        if (!TextUtils.isEmpty(message)) {
            intent.putExtra(DemoAppConstants.KEY_SNACKBAR_MSG, context.getClass().getSimpleName() + " " + message);
        }
        // log
        Utils.info(Utils.class, "showSnackBar send broadcast!!!");
        context.sendBroadcast(intent);
        Utils.info(Utils.class, "showSnackBar exit");
    }


    /**
     * Show toast
     *
     * @param context context
     * @param message message
     */
    public static void showToast(Context context, String message) {

        String msg = context.getClass().getSimpleName() + " " + message;

        // check if the main thread
        if (Looper.myLooper() == Looper.getMainLooper()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return;
        }

        // switch to main thread to show toast
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(() -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show());
    }

    public static void showCustomizedToast(Context context, String message) {
        // create customized toast view
        View toastView = LayoutInflater.from(context).inflate(R.layout.custom_toast, null);
        TextView toastText = toastView.findViewById(R.id.toast_text);
        toastText.setText(message);

        // show
        Toast customToast = new Toast(context);
        customToast.setView(toastView);
        customToast.setDuration(Toast.LENGTH_SHORT);
        customToast.setGravity(Gravity.CENTER, 0, 0);

        // check if the main thread
        if (Looper.myLooper() == Looper.getMainLooper()) {
            customToast.show();
            return;
        }

        // switch to main thread to show toast
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            @Override
            public void run() {
                customToast.show();
            }
        });
    }

    public static void showAlertDialog(Context context, String msg, DialogInterface.OnClickListener listener) {
        // check if context is activity
        if (!(context instanceof Activity)) {
            error(Utils.class, "context is not activity for showAlertDialog");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getResources().getString(R.string.dialog_info));
        builder.setMessage(msg);
        builder.setPositiveButton(context.getResources().getString(R.string.label_ok_btn),
                listener);

        builder.create().show();
    }

    /**
     * Check the object validity
     *
     * @param objs
     * @return
     */
    public static boolean checkValidObject(Object... objs) {
        for (Object o : objs) {
            if (o == null) {
                return false;
            }

        }
        return true;
    }



    public static class DialogButton {
        private String mText;
        private DialogInterface.OnClickListener mListener;

        public DialogButton(String text, DialogInterface.OnClickListener listener) {
            this.mText = text;
            this.mListener = listener;
        }

        public String getText() {
            return this.mText;
        }

        public DialogInterface.OnClickListener getListener() {
            return this.mListener;
        }
    }

    /**
     * Show alert dialog with two buttons
     * @param context context
     * @param titleRes title resource
     * @param msgRes message resource
     * @param nagitiveBtn nagitive button
     * @param positiveBtn positive button
     */
    public static void showAlertDialog(Context context, int titleRes, int msgRes, DialogButton nagitiveBtn, DialogButton positiveBtn) {
        // check if context is activity
        if (!(context instanceof Activity)) {
            error(Utils.class, "context is not activity for showAlertDialog");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getResources().getString(titleRes));
        builder.setMessage(context.getResources().getString(msgRes));
        builder.setNegativeButton(nagitiveBtn.getText(), nagitiveBtn.getListener());
        builder.setPositiveButton(positiveBtn.getText(), positiveBtn.getListener());
        builder.create().show();
    }

    /**
     * Show alert dialog with one buttons
     * @param context context
     * @param titleRes title resource
     * @param msgRes message resource
     * @param positiveBtn positive button
     */
    public static void showAlertDialog(Context context, int titleRes, int msgRes, DialogButton positiveBtn) {
        // check if context is activity
        if (!(context instanceof Activity)) {
            error(Utils.class, "context is not activity for showAlertDialog");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getResources().getString(titleRes));
        builder.setMessage(context.getResources().getString(msgRes));
        builder.setPositiveButton(positiveBtn.getText(), positiveBtn.getListener());
        builder.create().show();
    }

    /**
     * Show alert dialog with one buttons
     * @param context context
     * @param titleRes title resource
     * @param msg message resource
     * @param positiveBtn positive button
     */
    public static void showAlertDialog(Context context, int titleRes, String msg, DialogButton positiveBtn) {
        // check if context is activity
        if (!(context instanceof Activity)) {
            error(Utils.class, "context is not activity for showAlertDialog");
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getResources().getString(titleRes));
        builder.setMessage(msg);
        builder.setPositiveButton(positiveBtn.getText(), positiveBtn.getListener());
        builder.create().show();
    }


    public static void showAlertDialog(Context context,
                                       String msg,
                                       DialogInterface.OnClickListener listener1,
                                       DialogInterface.OnClickListener listener2) {
        // check if context is activity
        if (!(context instanceof Activity)) {
            error(Utils.class, "context is not activity for showAlertDialog");
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        LayoutInflater LayoutInflater =
                (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = LayoutInflater.inflate(R.layout.layout_alert_dialog, null);
        TextView message = dialogView.findViewById(R.id.dlg_message);
        message.setText(msg);

        builder.setTitle("Info:");
        builder.setView(dialogView);
        builder.setNegativeButton(context.getString(R.string.label_off),
                listener1);
        builder.setPositiveButton(context.getString(R.string.label_on),
                listener2);

        builder.create().show();
    }


    /**
     * Show progress dialog
     * @param context context
     * @param msg message
     * @return AlertDialog
     */
    public static AlertDialog showProgressDialog(Context context, String msg) {
        // check if context is activity
        if (!(context instanceof Activity)) {
            error(Utils.class, "context is not activity for showAlertDialog");
            return null;
        }
        // customize Layout
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.dialog_progress_ex, null);

        TextView textView = view.findViewById(R.id.progress_text);
        textView.setText(msg);

        ProgressBar progressBar = view.findViewById(R.id.progress_bar);
        progressBar.setIndeterminate(true);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(false)
                .create();

        dialog.show();
        return dialog;
    }

    public static void hideSoftKeyBoardFrom(@NonNull Context context, @NonNull View v) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

//    @Deprecated
//    public static void hideSystemUI(View v) {
//        v.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE
//                // Set the content to appear under the system bars so that the
//                // content doesn't resize when the system bars hide and show.
//                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
//                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
//                // Hide the nav bar and status bar
//                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//                | View.SYSTEM_UI_FLAG_FULLSCREEN);
//    }

    private static Process sActiveLogcatProcess;

    /**
     * Enum implementing Command Pattern for Logcat operations.
     */
    private enum LogTask {
        // Run once and wait for completion (e.g., clear buffer)
        SHORT {
            @Override
            String run(String cmd) throws Exception {
                Process process = new ProcessBuilder(cmd.trim().split("\\s+")).redirectErrorStream(true).start();
                String output = consumeInputStream(process.getInputStream());
                process.waitFor();
                return "Short task done: " + output;
            }
        },
        // Run and keep handle for later destruction (e.g., persistent logging)
        PERSISTENT {
            @Override
            String run(String cmd) throws Exception {
                // Command must not call waitFor() to stay alive in background
                sActiveLogcatProcess = new ProcessBuilder(cmd.trim().split("\\s+")).redirectErrorStream(true).start();
                return "Persistent task started: " + cmd;
            }
        };

        abstract String run(String cmd) throws Exception;
    }

    public static void enableLog(String enable, String path) {
        Utils.info(Utils.class, "enableLog: " + enable);
        
        // Always try to stop previous persistent logcat first
        stopLogcat();

        if (DemoAppConstants.TRUE.equals(enable)) {
            // Sequence: Clear (SHORT) -> Start Logging (PERSISTENT)
            dispatchLogTask(LogTask.SHORT, "logcat -c");
            dispatchLogTask(LogTask.PERSISTENT, "logcat -f " + path);
        } else {
            dispatchLogTask(LogTask.SHORT, "logcat -d");
        }
    }

    private static void dispatchLogTask(LogTask taskType, String cmd) {
        new ThreadHelper.Builder<String>()
                .setTask(() -> taskType.run(cmd))
                .setCallback(new ThreadHelper.ThreadCallback<String>() {
                    @Override public void onStarted() {}
                    @Override public void onSuccess(String result) { Utils.info(Utils.class, result); }
                    @Override public void onError(Exception e) { Utils.error(Utils.class, "Task Error [" + cmd + "]: " + e.getMessage()); }
                    @Override public void onCancelled() {}
                    @Override public void onFinished() {}
                })
                .setAutoShutDown(true)
                .build()
                .start();
    }

    /**
     * Stop the persistent logcat process.
     */
    private static void stopLogcat() {
        if (sActiveLogcatProcess != null) {
            Utils.info(Utils.class, "Stopping and destroying existing logcat process...");
            sActiveLogcatProcess.destroy();
            sActiveLogcatProcess = null;
        }
    }




    private static String consumeInputStream(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String s ;
        StringBuilder sb = new StringBuilder();
        while((s=br.readLine())!=null){
            System.out.println(s);
            sb.append(s);
        }
        return sb.toString();
    }



    /**
     * Blurs the given Bitmap image
     *
     * @param bitmap             Image to blur
     * @param applicationContext Application context
     * @return Blurred bitmap image
     */
    @WorkerThread
    public static Bitmap blurBitmap(@NonNull Bitmap bitmap,
                                    @NonNull Context applicationContext) {

        RenderScript rsContext = null;
        try {

            // Create the output bitmap
            Bitmap output = Bitmap.createBitmap(
                    bitmap.getWidth(), bitmap.getHeight(), bitmap.getConfig());

            // Blur the image
            rsContext = RenderScript.create(applicationContext, RenderScript.ContextType.DEBUG);
            Allocation inAlloc = Allocation.createFromBitmap(rsContext, bitmap);
            Allocation outAlloc = Allocation.createTyped(rsContext, inAlloc.getType());
            ScriptIntrinsicBlur theIntrinsic =
                    ScriptIntrinsicBlur.create(rsContext, Element.U8_4(rsContext));
            theIntrinsic.setRadius(10.f);
            theIntrinsic.setInput(inAlloc);
            theIntrinsic.forEach(outAlloc);
            outAlloc.copyTo(output);

            return output;
        } finally {
            if (rsContext != null) {
                rsContext.finish();
            }
        }
    }

    /**
     * Writes bitmap to a temporary file and returns the Uri for the file
     *
     * @param applicationContext Application context
     * @param bitmap             Bitmap to write to temp file
     * @return Uri for temp file with bitmap
     * @throws FileNotFoundException Throws if bitmap file cannot be found
     */
    public static Uri writeBitmapToFile(
            @NonNull Context applicationContext,
            @NonNull Bitmap bitmap) throws FileNotFoundException {

        String name = String.format("blur-filter-output-%s.png", UUID.randomUUID().toString());
        File outputDir = new File(applicationContext.getFilesDir(), DemoAppConstants.OUTPUT_PATH);
        if (!outputDir.exists()) {
            outputDir.mkdirs(); // should succeed
        }
        File outputFile = new File(outputDir, name);

        FileOutputStream out = null;
        try {
            out = new FileOutputStream(outputFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 0 /* ignored for PNG */, out);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignore) {
                }
            }

            sImagePath = outputFile.getPath();
        }
        return Uri.fromFile(outputFile);
    }

    public static int sNotifyID;

    /**
     * Create a Notification that is shown as a heads-up notification if possible.
     * <p>
     * For this codelab, this is used to show a notification so that you know when different steps
     * of the background work chain are starting
     *
     * @param context Context needed to create Toast
     * @param message Message shown on the notification
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    public static void makeStatusNotification(Context context, String message) {

        // Make a channel if necessary
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create the NotificationChannel, but only on API 26+ because
            // the NotificationChannel class is new and not in the support library
            CharSequence name = "Demoset notification channel";
            String description = "This is demoset notification";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel =
                    new NotificationChannel(DemoAppConstants.NOTIFY_CHANNEL_ID_DEFAULT, name, importance);
            channel.setDescription(description);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0L, 1000L, 1000L});
            channel.enableLights(true);
            channel.setLightColor(Color.RED);

            // Add the channel
            NotificationManager notificationManager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Create the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, DemoAppConstants.NOTIFY_CHANNEL_ID_DEFAULT)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(context.getString(R.string.app_name))
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        // Show the notification
        NotificationManagerCompat.from(context).notify(sNotifyID, builder.build());

        sNotifyID++;
    }

    /**
     * Method for sleeping for a fixed amount of time to emulate slower work
     */
    public static void delay(long time) {
        try {
            Thread.sleep(time, 0);
        } catch (InterruptedException e) {
            Log.d(DemoAppConstants.TAG_DEMO_SET, e.getMessage());
        }
    }


    interface PARAMS {
        void needFinish();
        String onPackageName();
        String onClasName();
    }
    public static void restartMainActivity(Context ctx, @NonNull PARAMS params) {
        // precondition
        params.needFinish();

        Intent it = new Intent(Intent.ACTION_MAIN);
        it.addCategory(Intent.CATEGORY_LAUNCHER);
        it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                Intent.FLAG_ACTIVITY_NO_ANIMATION);
        it.setClassName(params.onPackageName(), params.onClasName());
        ctx.startActivity(it);
    }

    // High performance
    public static String getProcessName() {
        try {
            File file = new File("/proc/" + android.os.Process.myPid() + "/" + "cmdline");
            BufferedReader mBufferedReader = new BufferedReader(new FileReader(file));
            String processName = mBufferedReader.readLine().trim();
            mBufferedReader.close();
            return processName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Normal
    public static String getProcessName(Context cxt, int pid) {
        ActivityManager am = (ActivityManager) cxt.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> runningApps = am.getRunningAppProcesses();
        if (runningApps == null) {
            return null;
        }
        for (ActivityManager.RunningAppProcessInfo procInfo : runningApps) {
            if (procInfo.pid == pid) {
                return procInfo.processName;
            }
        }
        return null;
    }

    /**
     * Used to check the validity of object.
     * @param objects
     * @return
     */
    public static boolean areAllNotNull(Object ... objects) {
        return Arrays.stream(objects).allMatch(Objects::nonNull);
    }

    /**
     * Checks if the array is null or empty.
     * @param array The array to check.
     * @param <T> The type of the array elements.
     * @return true if the array is null or empty; false otherwise.
     */
    public static <T> boolean isArrayNullOrEmpty(T[] array) {
        return array == null || array.length == 0;
    }


    /**
     * Build string map: key -> actual string in enum
     * @param context: Context
     * @return Map<String, String>
     */
    public static  Map<String, String> buildStringMap(Context context) {
        Map<String, String> stringMap = new HashMap<>();
        Class<?> rStringClass = R.string.class;

        for (Field field : rStringClass.getDeclaredFields()) {
            try {
                String key = field.getName(); // e.g., "start_service"
                int resId = field.getInt(null); // get the resource id
                String value = context.getApplicationContext().getString(resId); // get the string from the resource
                stringMap.put(key, value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        return stringMap;
    }

    /**
     * Get action bar height
     * @param context context
     * @return height value
     */
    public static int getActionBarHeight(Context context) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
            return TypedValue.complexToDimensionPixelSize(tv.data, context.getResources().getDisplayMetrics());
        }
        return 0;
    }


    /**
     * Dump arrayList info
     */
    public static void dumpArrayList(ArrayList<?> list) {
        Utils.info(Utils.class, "=================================");
        for (Object obj : list) {
            Utils.info(Utils.class, obj.toString());
        }
        Utils.info(Utils.class, "=================================");
    }

    /**
     * Gets the required Bluetooth permissions based on the Android version.
     *
     * @return An array of permission strings.
     */
    public static String[] getBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_ADVERTISE,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
            };
        } else {
            return new String[]{
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
            };
        }
    }
}

