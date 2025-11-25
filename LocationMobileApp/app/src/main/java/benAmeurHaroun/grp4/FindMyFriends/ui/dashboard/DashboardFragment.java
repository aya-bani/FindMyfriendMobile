package benAmeurHaroun.grp4.FindMyFriends.ui.dashboard;

import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import benAmeurHaroun.grp4.FindMyFriends.Constants;
import benAmeurHaroun.grp4.FindMyFriends.databinding.FragmentDashboardBinding;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        binding.bDashboardSendRequest.setOnClickListener((v)->{
            // Send SMS
            String number = binding.ettDashboardNumber.getText().toString();

            SmsManager manager = SmsManager.getDefault();
            manager.sendTextMessage(number, null, Constants.REQUEST_SMS_LOCATION, null, null);
        });




        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}