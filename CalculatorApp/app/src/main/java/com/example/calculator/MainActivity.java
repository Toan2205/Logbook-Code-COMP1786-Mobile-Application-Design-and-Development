package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {
    private static final String STATE_INPUT = "current_input";
    private static final String STATE_FIRST = "first_operand";
    private static final String STATE_OPERATOR = "selected_operator";
    private static final String STATE_NEW_OPERAND = "is_new_operand";
    private static final String STATE_RESULT = "result_shown";
    private static final String STATE_HAS_INPUT = "has_current_input";
    private static final String STATE_EXPRESSION = "expression";

    private TextView expressionDisplay;
    private TextView mainDisplay;
    private String currentInput = "0";
    private double firstOperand;
    private String selectedOperator;
    private boolean isNewOperand;
    private boolean resultShown;
    private boolean hasCurrentInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expressionDisplay = findViewById(R.id.expression_display);
        mainDisplay = findViewById(R.id.main_display);
        setUpNumberButtons();
        findViewById(R.id.button_decimal).setOnClickListener(v -> appendDecimal());
        findViewById(R.id.button_clear).setOnClickListener(v -> clearCalculator());
        findViewById(R.id.button_equals).setOnClickListener(v -> calculate());
        findViewById(R.id.button_add).setOnClickListener(v -> selectOperator("+"));
        findViewById(R.id.button_subtract).setOnClickListener(v -> selectOperator("-"));
        findViewById(R.id.button_multiply).setOnClickListener(v -> selectOperator("*"));
        findViewById(R.id.button_divide).setOnClickListener(v -> selectOperator("/"));

        if (savedInstanceState != null) restoreCalculatorState(savedInstanceState);
        updateMainDisplay();
    }

    private void setUpNumberButtons() {
        int[] numberButtonIds = {R.id.button_zero, R.id.button_one, R.id.button_two,
                R.id.button_three, R.id.button_four, R.id.button_five,
                R.id.button_six, R.id.button_seven, R.id.button_eight, R.id.button_nine};
        View.OnClickListener listener = view -> appendNumber(((Button) view).getText().toString());
        for (int id : numberButtonIds) findViewById(id).setOnClickListener(listener);
    }

    private void appendNumber(String digit) {
        if (isNewOperand || resultShown) {
            currentInput = digit;
            isNewOperand = false;
            if (resultShown) {
                selectedOperator = null;
                expressionDisplay.setText("");
                resultShown = false;
            }
        } else if (currentInput.equals("0")) {
            currentInput = digit;
        } else if (currentInput.length() < 15) {
            currentInput += digit;
        }
        hasCurrentInput = true;
        updateMainDisplay();
    }

    private void appendDecimal() {
        if (isNewOperand || resultShown) {
            currentInput = "0.";
            isNewOperand = false;
            if (resultShown) {
                selectedOperator = null;
                expressionDisplay.setText("");
                resultShown = false;
            }
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        hasCurrentInput = true;
        updateMainDisplay();
    }

    private void selectOperator(String operator) {
        if (!hasCurrentInput && selectedOperator == null) {
            showMessage(R.string.error_enter_number);
            return;
        }
        if (resultShown) {
            resultShown = false; // Continue calculating with the displayed result.
        }
        if (selectedOperator != null && isNewOperand) {
            selectedOperator = operator; // Repeated operator tap replaces the previous choice.
        } else {
            try {
                firstOperand = Double.parseDouble(currentInput);
            } catch (NumberFormatException e) {
                showMessage(R.string.error_invalid_input);
                return;
            }
            selectedOperator = operator;
            isNewOperand = true;
            hasCurrentInput = false;
        }
        expressionDisplay.setText(getString(R.string.expression_with_operator,
                formatNumber(firstOperand), displayOperator(selectedOperator)));
    }

    private void calculate() {
        if (selectedOperator == null) {
            showMessage(R.string.error_select_operator);
            return;
        }
        if (isNewOperand) {
            showMessage(R.string.error_enter_second_number);
            return;
        }

        final double secondOperand;
        try {
            secondOperand = Double.parseDouble(currentInput);
        } catch (NumberFormatException e) {
            showMessage(R.string.error_invalid_input);
            return;
        }
        if (selectedOperator.equals("/") && secondOperand == 0d) {
            mainDisplay.setText(R.string.error_division_by_zero);
            showMessage(R.string.error_division_by_zero);
            isNewOperand = true;
            return;
        }

        double result;
        switch (selectedOperator) {
            case "+": result = firstOperand + secondOperand; break;
            case "-": result = firstOperand - secondOperand; break;
            case "*": result = firstOperand * secondOperand; break;
            case "/": result = firstOperand / secondOperand; break;
            default:
                showMessage(R.string.error_invalid_input);
                return;
        }
        if (!Double.isFinite(result)) {
            showMessage(R.string.error_result_too_large);
            clearCalculator();
            return;
        }

        expressionDisplay.setText(getString(R.string.complete_expression,
                formatNumber(firstOperand), displayOperator(selectedOperator),
                formatNumber(secondOperand)));
        currentInput = formatNumber(result);
        mainDisplay.setText(currentInput);
        firstOperand = result;
        selectedOperator = null;
        isNewOperand = false;
        resultShown = true;
        hasCurrentInput = true;
    }

    private String displayOperator(String operator) {
        if ("*".equals(operator)) return getString(R.string.button_multiply);
        if ("/".equals(operator)) return getString(R.string.button_divide);
        if ("-".equals(operator)) return getString(R.string.button_subtract);
        return getString(R.string.button_add);
    }

    private String formatNumber(double value) {
        if (value == 0d) return "0";
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private void clearCalculator() {
        currentInput = "0";
        firstOperand = 0d;
        selectedOperator = null;
        isNewOperand = false;
        resultShown = false;
        hasCurrentInput = false;
        expressionDisplay.setText("");
        updateMainDisplay();
    }

    private void updateMainDisplay() { mainDisplay.setText(currentInput); }

    private void showMessage(int stringId) {
        Toast.makeText(this, stringId, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_INPUT, currentInput);
        outState.putDouble(STATE_FIRST, firstOperand);
        outState.putString(STATE_OPERATOR, selectedOperator);
        outState.putBoolean(STATE_NEW_OPERAND, isNewOperand);
        outState.putBoolean(STATE_RESULT, resultShown);
        outState.putBoolean(STATE_HAS_INPUT, hasCurrentInput);
        outState.putCharSequence(STATE_EXPRESSION, expressionDisplay.getText());
        super.onSaveInstanceState(outState);
    }

    private void restoreCalculatorState(Bundle state) {
        currentInput = state.getString(STATE_INPUT, "0");
        firstOperand = state.getDouble(STATE_FIRST, 0d);
        selectedOperator = state.getString(STATE_OPERATOR);
        isNewOperand = state.getBoolean(STATE_NEW_OPERAND, false);
        resultShown = state.getBoolean(STATE_RESULT, false);
        hasCurrentInput = state.getBoolean(STATE_HAS_INPUT, false);
        expressionDisplay.setText(state.getCharSequence(STATE_EXPRESSION, ""));
    }
}
