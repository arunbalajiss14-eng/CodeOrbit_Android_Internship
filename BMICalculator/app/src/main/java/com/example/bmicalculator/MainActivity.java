package com.example.bmicalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText heightInput, weightInput;
    TextView bmiValue, bmiCategory;
    View calculateButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Java variables to XML views using their IDs
        heightInput = findViewById(R.id.heightInput);
        weightInput = findViewById(R.id.weightInput);
        bmiValue = findViewById(R.id.bmiValue);
        bmiCategory = findViewById(R.id.bmiCategory);
        calculateButton = findViewById(R.id.calculateButton);

        // What happens when the button is clicked
        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBmi();
            }
        });
    }

    private void calculateBmi() {
        String heightText = heightInput.getText().toString().trim();
        String weightText = weightInput.getText().toString().trim();

        // Validation 1: empty fields
        if (heightText.isEmpty()) {
            heightInput.setError("Please enter your height");
            return;
        }
        if (weightText.isEmpty()) {
            weightInput.setError("Please enter your weight");
            return;
        }

        double heightCm, weightKg;
        try {
            heightCm = Double.parseDouble(heightText);
            weightKg = Double.parseDouble(weightText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation 2: realistic ranges
        if (heightCm < 50 || heightCm > 272) {
            heightInput.setError("Height must be between 50 and 272 cm");
            return;
        }
        if (weightKg < 10 || weightKg > 500) {
            weightInput.setError("Weight must be between 10 and 500 kg");
            return;
        }

        // BMI formula: weight (kg) / height (m) squared
        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);

        bmiValue.setText(String.format("%.1f", bmi));

        String category;
        int color;
        if (bmi < 18.5) {
            category = "Underweight";
            color = 0xFF00B8E6; // cyan
        } else if (bmi < 25) {
            category = "Normal weight";
            color = 0xFF36D399; // green
        } else if (bmi < 30) {
            category = "Overweight";
            color = 0xFFFFB547; // orange
        } else {
            category = "Obese";
            color = 0xFFFF647C; // red
        }

        bmiCategory.setText(category);
        bmiCategory.setTextColor(color);
        bmiValue.setTextColor(color);
    }
}