package com.tungsten.fcl.upgrade;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.widget.Toast;

import com.tungsten.fcl.R;
import com.tungsten.fclcore.task.Schedulers;
import com.tungsten.fclcore.task.Task;

public class UpdateChecker {

    public static final String UPDATE_CHECK_URL = "https://raw.githubusercontent.com/FCL-Team/FoldCraftLauncher/main/version_map.json";
    public static final String UPDATE_CHECK_URL_CN = "https://gitee.com/fcl-team/FCL-Repo/raw/main/res/version_map.json";

    private static UpdateChecker instance;

    public static UpdateChecker getInstance() {
        if (instance == null) instance = new UpdateChecker();
        return instance;
    }

    public boolean isChecking() {
        return false;
    }

    public Task<?> checkManually(Context context) {
        return check(context, true, true);
    }

    public Task<?> checkAuto(Context context) {
        return check(context, false, false);
    }

    public Task<?> check(Context context, boolean showBeta, boolean showAlert) {
        return Task.runAsync(() -> {
            if (showAlert) {
                Schedulers.androidUIThread().execute(() -> Toast.makeText(context, context.getString(R.string.update_not_exist), Toast.LENGTH_SHORT).show());
            }
        });
    }

    public Task<?> showCurrentChangelog(Context context) {
        return Task.runAsync(() -> Schedulers.androidUIThread().execute(() -> Toast.makeText(context, context.getString(R.string.update_changelog_not_found), Toast.LENGTH_SHORT).show()));
    }

    public static int getCurrentVersionCode(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            throw new IllegalStateException("Can't get current version code");
        }
    }

    public static boolean isIgnore(Context context, int code) {
        SharedPreferences prefs = context.getSharedPreferences("launcher", Context.MODE_PRIVATE);
        return prefs.getInt("ignore_update", -1) == code;
    }

    public static void setIgnore(Context context, int code) {
        context.getSharedPreferences("launcher", Context.MODE_PRIVATE)
                .edit().putInt("ignore_update", code).apply();
    }
}
