package com.liskovsoft.sharedutils.helpers;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;

import androidx.annotation.Nullable;

/**
 * ANDROID5: backports {@link ConnectivityManager#getActiveNetwork()} and
 * {@link NetworkCapabilities#NET_CAPABILITY_VALIDATED} (both added in API 23 / Android 6.0)
 * onto Android 5.0/5.1 (API 21-22) using {@link ConnectivityManager#getAllNetworks()} and
 * {@link ConnectivityManager#getActiveNetworkInfo()}. On API 23+ delegates directly to platform APIs.
 */
public final class NetworkCompat {
    private NetworkCompat() {
    }

    @Nullable
    @SuppressWarnings("deprecation")
    public static Network getActiveNetwork(@Nullable ConnectivityManager cm) {
        if (cm == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            return cm.getActiveNetwork();
        }
        try {
            NetworkInfo activeInfo = cm.getActiveNetworkInfo();
            Network[] networks = cm.getAllNetworks();
            if (networks == null || networks.length == 0) {
                return null;
            }
            if (activeInfo != null && activeInfo.isConnected()) {
                int targetType = activeInfo.getType();
                for (Network net : networks) {
                    NetworkInfo info = cm.getNetworkInfo(net);
                    if (info != null && info.isConnected() && info.getType() == targetType) {
                        return net;
                    }
                }
            }
            for (Network net : networks) {
                NetworkInfo info = cm.getNetworkInfo(net);
                if (info != null && info.isConnected()) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                    if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        return net;
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    public static boolean isValidated(@Nullable NetworkCapabilities caps) {
        if (caps == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        }
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
