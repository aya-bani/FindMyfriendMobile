package benAmeurHaroun.grp4.FindMyFriends;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MySMSReciever extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO: This method is called when the BroadcastReceiver is receiving an
        // Intent broadcast.
        String messageBody, phoneNumber;
        if (intent.getAction().equals(Constants.SMS_RECEIVED_INTENT_NAME)) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                final SmsMessage[] messages = new SmsMessage[pdus.length];
                for (int i = 0; i < pdus.length; i++) {
                    messages[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
                }
                if (messages.length > -1) {
                    messageBody = messages[0].getMessageBody();
                    phoneNumber = messages[0].getDisplayOriginatingAddress();

                    if (messageBody.contains(Constants.REQUEST_SMS_LOCATION)){
                        // lancer service localisation => renvoyer dans un sms
                        Intent i = new Intent(context, MyGpsLocationService.class);
                        i.putExtra(Constants.SENDER_INTENT_NAME, phoneNumber);
                        context.startService(i);
                    }
                    if(messageBody.startsWith(Constants.SMS_LOCATION)){
                        String[] t = messageBody.split("#");
                        String longtitude = t[1];
                        String latitude = t[2];
                        NotificationCompat.Builder mynotif = new NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID);
                        mynotif.setContentTitle("Position Recu");
                        mynotif.setContentText("Appuiyer pour la position sur map");
                        mynotif.setSmallIcon(android.R.drawable.ic_dialog_map);
                        mynotif.setAutoCancel(true);
                        
                        Intent i = new Intent(context, MapsActivity.class);
                        i.putExtra("longitude", longtitude);
                        i.putExtra("latitude", latitude);

                        PendingIntent pi = PendingIntent.getActivity(context, 0, i, PendingIntent.FLAG_MUTABLE);

                        mynotif.setContentIntent(pi);


                        NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
                        NotificationChannel canal = new NotificationChannel(Constants.NOTIFICATION_CHANNEL_ID, "Canal pour notre application", NotificationManager.IMPORTANCE_DEFAULT);
                        managerCompat.createNotificationChannel(canal);
                        managerCompat.notify(0, mynotif.build());

                    }
                }
            }
        }
    }
}