package com.example.ngitungreceh;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class ReminderScheduler {

    public static final String PREF = "pengingat_gaji";

    public static String tanggalHariIni() {
        return new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());
    }

    public static void jadwalkan(Context context, boolean besok) {

        SharedPreferences pref = context.getSharedPreferences(
                PREF,
                Context.MODE_PRIVATE
        );

        int jam = pref.getInt("jam", 20);
        int menit = pref.getInt("menit", 0);

        boolean sudahIsiHariIni = tanggalHariIni().equals(
                pref.getString("tanggal_input", "")
        );

        Calendar waktu = Calendar.getInstance();
        waktu.set(Calendar.HOUR_OF_DAY, jam);
        waktu.set(Calendar.MINUTE, menit);
        waktu.set(Calendar.SECOND, 0);
        waktu.set(Calendar.MILLISECOND, 0);

        if (besok || sudahIsiHariIni ||
                waktu.getTimeInMillis() <= System.currentTimeMillis()) {
            waktu.add(Calendar.DAY_OF_MONTH, 1);
        }

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction("com.example.ngitungreceh.REMINDER");

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager)
                context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {

            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    waktu.getTimeInMillis(),
                    pendingIntent
            );

        } else {

            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    waktu.getTimeInMillis(),
                    pendingIntent
            );
        }
    }
}
