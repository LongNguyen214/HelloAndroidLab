package com.example.helloandroidlab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView textViewResultDisplay;
    private String currentOperand = "";
    private String previousOperand = "";
    private String currentOperator = "";
    private boolean operatorPressed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this); // Disabled for simplicity with calculator layout
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textViewResultDisplay = findViewById(R.id.textViewResultDisplay);

        // Number buttons
        findViewById(R.id.button0).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button1).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button2).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button3).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button4).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button5).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button6).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button7).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button8).setOnClickListener(this::onNumberClick);
        findViewById(R.id.button9).setOnClickListener(this::onNumberClick);

        // Operator buttons
        findViewById(R.id.buttonAdd).setOnClickListener(this::onOperatorClick);
        findViewById(R.id.buttonMinus).setOnClickListener(this::onOperatorClick);
        findViewById(R.id.buttonMultiple).setOnClickListener(this::onOperatorClick);
        findViewById(R.id.buttonDivide).setOnClickListener(this::onOperatorClick);

        // Equals button
        findViewById(R.id.buttonResult).setOnClickListener(this::onEqualsClick);

        // Delete button
        findViewById(R.id.buttonDelete).setOnClickListener(this::onDeleteClick);
    }

    private void onNumberClick(View view) {
        Button button = (Button) view;
        if (operatorPressed) {
            currentOperand = ""; // Start new operand after operator
            operatorPressed = false;
        }
        if (textViewResultDisplay.getText().toString().equals("0") || textViewResultDisplay.getText().toString().equals("Error")) {
            currentOperand = button.getText().toString();
        } else {
            currentOperand += button.getText().toString();
        }
        textViewResultDisplay.setText(currentOperand);
    }

    private void onOperatorClick(View view) {
        Button button = (Button) view;
        if (!currentOperand.isEmpty()) { // An operand exists
            if (!previousOperand.isEmpty() && !currentOperator.isEmpty()) { // A previous operation is pending
                calculateResult(); // Calculate previous result first
            }
            previousOperand = currentOperand;
            currentOperand = ""; // Reset for next operand
        }
        // Even if currentOperand is empty, we might want to change operator if previousOperand exists
        if (!previousOperand.isEmpty()) {
            currentOperator = button.getText().toString();
            textViewResultDisplay.setText(previousOperand + " " + currentOperator);
            operatorPressed = true;
        } else if (currentOperand.isEmpty() && button.getText().toString().equals("-")) {
            // Handle negative sign for the first number
            currentOperand = "-";
            textViewResultDisplay.setText(currentOperand);
            operatorPressed = false; // Not an operator yet, just a sign
        }
    }

    private void onEqualsClick(View view) {
        if (!currentOperand.isEmpty() && !previousOperand.isEmpty() && !currentOperator.isEmpty()) {
            calculateResult();
            currentOperator = ""; // Reset operator after equals
            // currentOperand will hold the result, previousOperand is cleared by calculateResult
        }
    }

    private void calculateResult() {
        if (currentOperand.isEmpty() || previousOperand.isEmpty() || currentOperator.isEmpty()) {
            return;
        }

        double prev = 0;
        double curr = 0;
        try {
            prev = Double.parseDouble(previousOperand);
            curr = Double.parseDouble(currentOperand);
        } catch (NumberFormatException e) {
            textViewResultDisplay.setText("Error");
            clearCalculatorState();
            return;
        }

        double result = 0;
        boolean error = false;

        switch (currentOperator) {
            case "+":
                result = prev + curr;
                break;
            case "-":
                result = prev - curr;
                break;
            case "*":
                result = prev * curr;
                break;
            case "/":
                if (curr == 0) {
                    textViewResultDisplay.setText("Error");
                    error = true;
                } else {
                    result = prev / curr;
                }
                break;
        }

        if (error) {
            clearCalculatorState();
        } else {
            // Display result, remove .0 if it's an integer
            if (result == (long) result) {
                textViewResultDisplay.setText(String.format("%d", (long) result));
            } else {
                textViewResultDisplay.setText(String.format("%s", result));
            }
            currentOperand = textViewResultDisplay.getText().toString();
            previousOperand = ""; // Calculation done, clear previous operand
            // currentOperator is cleared by onEqualsClick or overwritten by next operator
            operatorPressed = true; // After a calculation, next number will start a new operand
        }
    }

    private void onDeleteClick(View view) {
        if (operatorPressed && !currentOperand.isEmpty()){ //If operator was just pressed, and we have a current operand (which is the result)
             // Allow deleting digits from the result if user wants to modify it
             if (currentOperand.length() > 0) {
                currentOperand = currentOperand.substring(0, currentOperand.length() - 1);
                if (currentOperand.isEmpty()) {
                    textViewResultDisplay.setText("0");
                } else {
                    textViewResultDisplay.setText(currentOperand);
                }
            }
        } else if (!currentOperand.isEmpty()) {
            currentOperand = currentOperand.substring(0, currentOperand.length() - 1);
            if (currentOperand.isEmpty()) {
                textViewResultDisplay.setText("0");
            } else {
                textViewResultDisplay.setText(currentOperand);
            }
        } else if (!previousOperand.isEmpty() && !currentOperator.isEmpty()) {
            // Clear operator
            currentOperator = "";
            currentOperand = previousOperand; // Restore previous operand as current
            previousOperand = "";
            textViewResultDisplay.setText(currentOperand);
            operatorPressed = false;
        } else {
            clearCalculatorState();
            textViewResultDisplay.setText("0");
        }
    }

    private void clearCalculatorState() {
        currentOperand = "";
        previousOperand = "";
        currentOperator = "";
        operatorPressed = false;
    }
}