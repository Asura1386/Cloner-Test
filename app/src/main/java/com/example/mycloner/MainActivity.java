package com.example.mycloner;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQUEST_PROVISION = 1001;
    private DevicePolicyManager dpm;
    private ComponentName adminComponent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Buat layout sederhana sendiri

        dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        adminComponent = MyDeviceAdminReceiver.getComponentName(this);

        Button btnCreate = findViewById(R.id.btn_create_profile);
        btnCreate.setOnClickListener(v -> startProvisioning());
    }

    private void startProvisioning() {
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)) {
            Toast.makeText(this, "Perangkat tidak mendukung Work Profile", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE);
        intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, adminComponent);
        // Optional: skip encryption prompt jika device sudah encrypted
        // intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, true);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQUEST_PROVISION);
        } else {
            Toast.makeText(this, "Tidak bisa memulai provisioning", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PROVISION) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "Work Profile berhasil dibuat!", Toast.LENGTH_LONG).show();
                // Setelah ini, profile sudah aktif dan kamu bisa mulai clone app
            } else {
                Toast.makeText(this, "Provisioning gagal atau dibatalkan", Toast.LENGTH_LONG).show();
            }
        }
    }
}
