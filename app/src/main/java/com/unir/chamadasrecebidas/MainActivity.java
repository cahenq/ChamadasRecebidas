package com.unir.chamadasrecebidas;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final int PHONE_PERMISSION_REQUEST = 1;
    private static final String[] PHONE_PERMISSIONS = {
            Manifest.permission.READ_PHONE_STATE, Manifest.permission.READ_CALL_LOG
    };

    private final ArrayList<IncomingNumber> arrayList = new ArrayList<>();
    private RecyclerAdapter recyclerAdapter;
    private TextView textView;
    private View permissionsPanel;
    private boolean requestedPermissions;

    private final BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            readFromDB();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        textView = findViewById(R.id.text_message);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        recyclerAdapter = new RecyclerAdapter(arrayList, this);
        recyclerView.setAdapter(recyclerAdapter);

        permissionsPanel = findViewById(R.id.permissions_panel);
        findViewById(R.id.btn_permissions).setOnClickListener(view -> askForPhonePermissions());
    }

    @Override
    protected void onStart() {
        super.onStart();
        ContextCompat.registerReceiver(this, broadcastReceiver,
                new IntentFilter(DbContract.UPDATE_UI_FILTER), ContextCompat.RECEIVER_NOT_EXPORTED);
        readFromDB();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionsPanel();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(broadcastReceiver);
        super.onStop();
    }

    private void askForPhonePermissions() {
        if (requestedPermissions
                && !shouldShowRequestPermissionRationale(PHONE_PERMISSIONS[0])
                && !shouldShowRequestPermissionRationale(PHONE_PERMISSIONS[1])) {
            Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", getPackageName(), null));
            startActivity(settings);
            return;
        }

        requestedPermissions = true;
        requestPermissions(PHONE_PERMISSIONS, PHONE_PERMISSION_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PHONE_PERMISSION_REQUEST) {
            updatePermissionsPanel();
        }
    }

    private void updatePermissionsPanel() {
        boolean granted = checkSelfPermission(PHONE_PERMISSIONS[0]) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(PHONE_PERMISSIONS[1]) == PackageManager.PERMISSION_GRANTED;
        permissionsPanel.setVisibility(granted ? View.GONE : View.VISIBLE);
    }

    public void readFromDB() {
        arrayList.clear();
        try (DbHelper dbHelper = new DbHelper(this);
             Cursor res = dbHelper.readNumber(dbHelper.getReadableDatabase())) {
            int id = res.getColumnIndexOrThrow(DbContract.ID);
            int number = res.getColumnIndexOrThrow(DbContract.INCOMING_NUMBER);
            int name = res.getColumnIndexOrThrow(DbContract.CONTACT_NAME);
            int count = res.getColumnIndexOrThrow(DbContract.CALL_COUNT);
            while (res.moveToNext()) {
                arrayList.add(new IncomingNumber(res.getLong(id), res.getString(number),
                        res.getString(name), res.getInt(count)));
            }
        }
        textView.setVisibility(arrayList.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerAdapter.notifyDataSetChanged();
    }

    void showEditDialog(IncomingNumber item) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setHint(R.string.contact_name);
        input.setText(item.getName());
        input.setSelectAllOnFocus(true);

        FrameLayout container = new FrameLayout(this);
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, 0, padding, 0);
        container.addView(input, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.edit_contact)
                .setMessage(item.getNumber())
                .setView(container)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        input.requestFocus();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                input.setError(getString(R.string.name_required));
                return;
            }

            try (DbHelper dbHelper = new DbHelper(this)) {
                dbHelper.updateName(item.getId(), name);
            }
            readFromDB();
            dialog.dismiss();
        });
    }

    void showDeleteDialog(IncomingNumber item) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_contact)
                .setMessage(getString(R.string.confirm_delete, item.getNumber()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    try (DbHelper dbHelper = new DbHelper(this)) {
                        dbHelper.deleteNumber(item.getId());
                    }
                    readFromDB();
                })
                .show();
    }
}
