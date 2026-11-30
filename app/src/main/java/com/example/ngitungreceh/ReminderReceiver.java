
package com.example.ngitungreceh;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "pengingat_gaji";

    @Override
    public void onReceive(Context context, Intent intent) {

        // Jika HP baru dinyalakan, jadwalkan ulang pengingat.
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            ReminderScheduler.jadwalkan(context, false);
            return;
        }

        SharedPreferences pref = context.getSharedPreferences(
                ReminderScheduler.PREF,
                Context.MODE_PRIVATE
        );

        boolean sudahIsiHariIni =
                ReminderScheduler.tanggalHariIni().equals(
                        pref.getString("tanggal_input", "")
                );

        // Tampilkan pengingat hanya jika belum mengisi gaji hari ini.
        if (!sudahIsiHariIni) {
            tampilkanNotifikasi(context);
        }

        // Jadwalkan pengingat berikutnya untuk besok.
        ReminderScheduler.jadwalkan(context, true);
    }

    private void tampilkanNotifikasi(Context context) {

        NotificationManager manager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE
                );

        if (manager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Gaji",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            channel.setDescription(
                    "Pengingat untuk mengisi data gaji harian"
            );

            manager.createNotificationChannel(channel);
        }

        Intent bukaAplikasi = new Intent(context, MainActivity.class);

        PendingIntent bukaPendingIntent = PendingIntent.getActivity(
                context,
                2001,
                bukaAplikasi,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        android.app.Notification notifikasi =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("Pengingat NgitungReceh")
                        .setContentText(
                                "Jangan lupa isi data gaji hari ini!"
                        )
                        .setContentIntent(bukaPendingIntent)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .build();

        manager.notify(1001, notifikasi);
    }
}
