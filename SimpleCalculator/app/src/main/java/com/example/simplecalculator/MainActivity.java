package com.example.simplecalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView resultText, expressionText;

    String current = "";      // number being typed
    double first = 0;         // first number
    String op = "";           // + - × ÷
    boolean hasFirst = false;
    boolean justCalculated = false;

    final String PLUS = "+";
    final String MINUS = "\u2212";
    final String TIMES = "\u00D7";
    final String DIVIDE = "\u00F7";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        resultText = findViewById(R.id.resultText);
        expressionText = findViewById(R.id.expressionText);
    }

    // Number buttons 0-9
    public void onDigit(View v) {
        String digit = ((Button) v).getText().toString();
        if (justCalculated) {
            current = "";
            justCalculated = false;
        }
        if (current.length() >= 12) return;
        if (current.equals("0")) {
            current = digit;
        } else {
            current = current + digit;
        }
        updateDisplay();
    }

    // Decimal point
    public void onDot(View v) {
        if (justCalculated) {
            current = "";
            justCalculated = false;
        }
        if (current.isEmpty()) {
            current = "0.";
        } else if (!current.contains(".")) {
            current = current + ".";
        }
        updateDisplay();
    }

    // + - × ÷
    public void onOperator(View v) {
        String symbol = ((Button) v).getText().toString();
        justCalculated = false;

        if (current.isEmpty()) {
            // Change the operator if one is already chosen
            if (hasFirst) {
                op = symbol;
                updateDisplay();
            }
            return;
        }

        double number = Double.parseDouble(current);
        if (hasFirst && !op.isEmpty()) {
            Double result = calculate(first, number, op);
            if (result == null) return;   // division by zero
            first = result;
        } else {
            first = number;
        }
        hasFirst = true;
        op = symbol;
        current = "";
        updateDisplay();
    }

    // = button
    public void onEquals(View v) {
        if (!hasFirst || current.isEmpty()) return;

        double second = Double.parseDouble(current);
        Double result = calculate(first, second, op);
        if (result == null) return;

        expressionText.setText(formatNumber(first) + " " + op + " " + formatNumber(second) + " =");
        current = formatNumber(result);
        resultText.setText(current);
        hasFirst = false;
        op = "";
        justCalculated = true;
    }

    // C button
    public void onClear(View v) {
        resetAll();
        updateDisplay();
    }

    // Delete one character
    public void onDelete(View v) {
        if (justCalculated) {
            resetAll();
        } else if (!current.isEmpty()) {
            current = current.substring(0, current.length() - 1);
        }
        updateDisplay();
    }

    // Does the maths. Returns null when division by zero happens.
    private Double calculate(double a, double b, String operator) {
        if (operator.equals(PLUS)) {
            return a + b;
        } else if (operator.equals(MINUS)) {
            return a - b;
        } else if (operator.equals(TIMES)) {
            return a * b;
        } else if (operator.equals(DIVIDE)) {
            if (b == 0) {
                Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                resetAll();
                resultText.setText("Error");
                expressionText.setText("Cannot divide by zero");
                return null;
            }
            return a / b;
        }
        return b;
    }

    private void resetAll() {
        current = "";
        first = 0;
        op = "";
        hasFirst = false;
        justCalculated = false;
    }

    private void updateDisplay() {
        resultText.setText(current.isEmpty() ? "0" : current);
        if (hasFirst) {
            expressionText.setText(formatNumber(first) + " " + op);
        } else {
            expressionText.setText("");
        }
    }

    // 5.0 becomes 5, 0.3000000 becomes 0.3
    private String formatNumber(double value) {
        if (value == (long) value && Math.abs(value) < 1e12) {
            return String.valueOf((long) value);
        }
        String s = String.format("%.8f", value);
        s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }
}