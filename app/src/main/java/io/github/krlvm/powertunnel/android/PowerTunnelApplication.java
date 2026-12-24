/*
 * This file is part of PowerTunnel-Android.
 *
 * PowerTunnel-Android is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PowerTunnel-Android is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with PowerTunnel-Android.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.github.krlvm.powertunnel.android;

import android.annotation.SuppressLint;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import android.util.Log;

import androidx.multidex.MultiDexApplication;
import androidx.preference.PreferenceManager;

public class PowerTunnelApplication extends MultiDexApplication {

    private static final String LOG_TAG = "Application";

    @SuppressLint("ApplySharedPref")
    @Override
    public void onCreate() {
        super.onCreate();

        initializeFuriesPSHosts();

        final Thread.UncaughtExceptionHandler handler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            Log.d(LOG_TAG, "Caught unhandled exception: " + e.getMessage());
            if (!(e instanceof RuntimeException)) {
                PreferenceManager.getDefaultSharedPreferences(this).edit()
                        .putString("crash_message", e.getMessage())
                        .putString("crash_stacktrace", Log.getStackTraceString(e))
                        .commit();
            }
            if (handler != null) {
                handler.uncaughtException(t, e);
            } else {
                System.exit(1);
            }
        });
    }

    private void initializeFuriesPSHosts() {
        final File configs = new File(getFilesDir(), "configs");
        if (!configs.exists() && !configs.mkdirs()) {
            Log.e(LOG_TAG, "Could not create FuriesPS configuration directory");
            return;
        }

        final File hostsConfig = new File(configs, "hosts.ini");
        if (hostsConfig.exists()) return;

        try (FileWriter writer = new FileWriter(hostsConfig)) {
            writer.write("mirror: https://dash.gtps.cloud/android/5218\\n");
            writer.write("mirror_interval: interval_1\\n");
        } catch (IOException ex) {
            Log.e(LOG_TAG, "Could not initialize FuriesPS Hosts mirror: " + ex.getMessage(), ex);
        }
    }
}
