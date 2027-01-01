package com.tungsten.fcl.upgrade;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.widget.Toast;

import com.google.gson.reflect.TypeToken;
import com.tungsten.fcl.R;
import com.tungsten.fclcore.task.Schedulers;
import com.tungsten.fclcore.task.Task;
import com.tungsten.fclcore.util.gson.JsonUtils;
import com.tungsten.fclcore.util.io.NetworkUtils;
import com.tungsten.fcllibrary.util.LocaleUtils;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class UpdateChecker {

    public static final String UPDATE_CHECK_URL = "https://raw.githubusercontent.com/FCL-Team/FoldCraftLauncher/main/version_map.json";
    public static final String UPDATE_CHECK_URL_CN = "https://gitee.com/fcl-team/FCL-Repo/raw/main/res/version_map.json";

    private static UpdateChecker instance;

    public static UpdateChecker getInstance() {
        if (instance == null) {
            instance = new UpdateChecker();
        }
        return instance;
    }

    private final AtomicBoolean changelogLoading = new AtomicBoolean(false);

    public boolean isChecking() {
        return false;
    }

    public UpdateChecker() {

    }

    public Task<?> checkManually(Context context) {
        return check(context, true, true);
    }

    public Task<?> showCurrentChangelog(Context context) {
        if (!changelogLoading.compareAndSet(false, true)) {
            return Task.runAsync(() -> {});
        }
        return Task.runAsync(() -> {
            try {
                String res = NetworkUtils.doGet(NetworkUtils.toURL(LocaleUtils.isChinese(context) ? UPDATE_CHECK_URL_CN : UPDATE_CHECK_URL));
                ArrayList<RemoteVersion> versions = JsonUtils.GSON.fromJson(res, new TypeToken<ArrayList<RemoteVersion>>(){}.getType());
                RemoteVersion current = versions.stream()
                        .filter(version -> version.getVersionCode() == getCurrentVersionCode(context))
                        .findFirst()
                        .orElse(null);
                if (current == null || current.getDescription() == null || current.getDescription().isEmpty()) {
                    Schedulers.androidUIThread().execute(() -> Toast.makeText(context, context.getString(R.string.update_changelog_not_found), Toast.LENGTH_SHORT).show());
                    return;
                }
                Schedulers.androidUIThread().execute(() -> new ChangelogDialog(context, current).show());
