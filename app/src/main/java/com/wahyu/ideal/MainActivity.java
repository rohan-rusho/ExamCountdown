package com.wahyu.ideal;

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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class MainActivity extends AppCompatActivity {

    private EditText editTextToday, editTextExam;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextToday = findViewById(R.id.editTextToday);
        editTextExam = findViewById(R.id.editTextExam);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Days left will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDaysLeft();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDaysLeft() {
        String todayStr = editTextToday.getText().toString().trim();
        String examDateStr = editTextExam.getText().toString().trim();

        if (todayStr.isEmpty() || examDateStr.isEmpty()) {
            Toast.makeText(this, "Enter both today's date and the exam date.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            LocalDate today = LocalDate.parse(todayStr, dtf);
            LocalDate exam = LocalDate.parse(examDateStr, dtf);

            long daysLeft = ChronoUnit.DAYS.between(today, exam);
            if (daysLeft < 0) {
                resultText = "Exam date has already passed!";
            } else if (daysLeft == 0) {
                resultText = "Your exam is TODAY!";
            } else if (daysLeft == 1) {
                resultText = "1 day left until your exam.";
            } else {
                resultText = daysLeft + " days left until your exam.";
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (DateTimeParseException e) {
            Toast.makeText(this, "Enter dates in yyyy-MM-dd format.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ExamCountdown Result", resultText);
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
        editTextToday.setText("");
        editTextExam.setText("");
        resultText = "";
        textResult.setText("Days left will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}