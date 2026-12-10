package com.unir.chamadasrecebidas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.TelephonyManager;

public class NumberReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) {
            return;
        }

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        if (TelephonyManager.EXTRA_STATE_IDLE.equals(state)) {
            try (DbHelper dbHelper = new DbHelper(context)) {
                dbHelper.clearRingingNumbers();
            }
            return;
        }

        if (!TelephonyManager.EXTRA_STATE_RINGING.equals(state)) {
            return;
        }

        String number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        if (number == null || number.trim().isEmpty()) {
            return;
        }

        try (DbHelper dbHelper = new DbHelper(context)) {
            if (dbHelper.addNumber(number.trim(), dbHelper.getWritableDatabase())) {
                Intent update = new Intent(DbContract.UPDATE_UI_FILTER).setPackage(context.getPackageName());
                context.sendBroadcast(update);
            }
        }
    }
}
