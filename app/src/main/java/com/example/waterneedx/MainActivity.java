package com.example.waterneedx;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWeight, editTextActivity;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWeight = findViewById(R.id.editTextWeight);
        editTextActivity = findViewById(R.id.editTextActivity);
        btnCalculate = findViewById(R.id.btnCalculateWater);
        btnCopy = findViewById(R.id.btnCopyWaterNeed);
        btnShare = findViewById(R.id.btnShareWaterNeed);
        btnReset = findViewById(R.id.btnResetWaterNeed);
        resultCard = findViewById(R.id.resultCardWaterNeedX);
        textResult = findViewById(R.id.textWaterNeedResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Results will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateWaterNeed());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWaterNeed() {
        String weightStr = editTextWeight.getText().toString().trim();
        String activityStr = editTextActivity.getText().toString().trim();

        if (weightStr.isEmpty() || activityStr.isEmpty()) {
            Toast.makeText(this, "Enter weight and activity level.", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight;
        int activityLevel;
        try {
            weight = Double.parseDouble(weightStr.replaceAll("[^0-9.\\-]", ""));
            activityLevel = Integer.parseInt(activityStr.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid values.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (weight <= 0) {
            Toast.makeText(this, "Weight must be positive.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (activityLevel < 1 || activityLevel > 3) {
            Toast.makeText(this, "Activity should be 1 (Low), 2 (Mod), or 3 (High).", Toast.LENGTH_SHORT).show();
            return;
        }

        // Basic daily intake: 35 ml per kg
        double multiplier;
        if (activityLevel == 1) multiplier = 1.0;
        else if (activityLevel == 2) multiplier = 1.2;
        else multiplier = 1.4;
        double waterMl = weight * 35.0 * multiplier;
        double waterL = waterMl / 1000.0;

        DecimalFormat df = new DecimalFormat("#.##");

        String activityLabel = activityLevel == 1 ? "Low" : (activityLevel == 2 ? "Moderate" : "High");
        resultText = "Daily water need = " + df.format(waterL) + " L\n(Activity: " + activityLabel + ")";
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WaterNeedX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWeight.setText("");
        editTextActivity.setText("");
        resultText = "";
        textResult.setText("Results will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}