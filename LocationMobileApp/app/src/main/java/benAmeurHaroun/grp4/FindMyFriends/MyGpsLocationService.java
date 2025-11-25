package benAmeurHaroun.grp4.FindMyFriends;


import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.telephony.SmsManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class MyGpsLocationService extends Service {
    public MyGpsLocationService() {

    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String number = intent.getStringExtra(Constants.SENDER_INTENT_NAME);
        FusedLocationProviderClient mClient = LocationServices.getFusedLocationProviderClient(this);

        mClient.getLastLocation().addOnSuccessListener((location -> {
            if(location!=null){
                double longtitude = location.getLongitude();
                double latitude = location.getLatitude();
                SmsManager manager = SmsManager.getDefault();
                manager.sendTextMessage(number, null, Constants.SMS_LOCATION + longtitude + "#"+ latitude, null, null);
            }
        }));
        // localisation
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
}