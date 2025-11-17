package com.mcafirst.findmyevent.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.mcafirst.findmyevent.R;

public class TicketActivity extends AppCompatActivity {
    private ImageView ivQr;
    private TextView tvTicketId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        ivQr = findViewById(R.id.ivQr);
        tvTicketId = findViewById(R.id.tvTicketId);

        String ticketId = getIntent().getStringExtra("ticketId");
        if (ticketId == null) {
            ticketId = "UNKNOWN_TICKET";
        }

        tvTicketId.setText(ticketId);

        try {
            // encode string (prefix to indicate ticket)
            String payload = "FME_TICKET:" + ticketId;
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(payload, BarcodeFormat.QR_CODE, 400, 400);
            ivQr.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
