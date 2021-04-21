package com.example.bluetoothdummy.classes;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.bluetoothdummy.R;

import java.util.Random;

public class PeekTimeService extends BroadcastReceiver {

    private String channelID = "BluetoothDummy";

    @Override
    public void onReceive(Context context, Intent intent) {
        createNotificationChannel(context);
        Notification notification = new NotificationCompat.Builder(context, channelID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getResources().getColor(R.color.yellowColorLight))
                .setContentTitle("Peek Time Alert")
                .setContentText("Its 06:00 PM, peek time has been reached time to close some appliances.")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Its 06:00 PM, peek time has been reached time to close some appliances."))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(new Random().nextInt(), notification);
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Notification Channel Name";
            String description = "Notification Channel Description";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(channelID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
