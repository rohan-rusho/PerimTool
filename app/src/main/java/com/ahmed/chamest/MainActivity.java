package com.ahmed.chamest;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerShape;
    private LinearLayout dimensionsContainer;
    private AppCompatButton btnCalculatePerimeter, btnCopyPerimeter, btnSharePerimeter, btnResetPerimTool;
    private CardView resultCardPerimTool;
    private TextView textPerimeterResult;

    private List<EditText> dimensionInputs = new ArrayList<>();

    private String[] shapes = {"Rectangle", "Circle", "Triangle"};
    // Add more shapes as needed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerShape = findViewById(R.id.spinnerShape);
        dimensionsContainer = findViewById(R.id.dimensionsContainer);
        btnCalculatePerimeter = findViewById(R.id.btnCalculatePerimeter);
        btnCopyPerimeter = findViewById(R.id.btnCopyPerimeter);
        btnSharePerimeter = findViewById(R.id.btnSharePerimeter);
        btnResetPerimTool = findViewById(R.id.btnResetPerimTool);
        resultCardPerimTool = findViewById(R.id.resultCardPerimTool);
        textPerimeterResult = findViewById(R.id.textPerimeterResult);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, shapes);
        spinnerShape.setAdapter(adapter);

        spinnerShape.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateDimensionsInputs(shapes[position]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnCalculatePerimeter.setOnClickListener(v -> calculatePerimeter());
        btnCopyPerimeter.setOnClickListener(v -> copyPerimeterResult());
        btnSharePerimeter.setOnClickListener(v -> sharePerimeterResult());
        btnResetPerimTool.setOnClickListener(v -> resetAll());

        textPerimeterResult.setText("Perimeter: --");
    }

    private void updateDimensionsInputs(String shape) {
        dimensionsContainer.removeAllViews();
        dimensionInputs.clear();

        if (shape.equals("Rectangle")) {
            addDimensionInput("Length");
            addDimensionInput("Width");
        } else if (shape.equals("Circle")) {
            addDimensionInput("Radius");
        } else if (shape.equals("Triangle")) {
            addDimensionInput("Side A");
            addDimensionInput("Side B");
            addDimensionInput("Side C");
        }
        // Add more shapes as needed
    }

    private void addDimensionInput(String label) {
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTextColor(getResources().getColor(android.R.color.darker_gray));
        labelView.setPadding(0, 12, 0, 4);

        EditText input = new EditText(this);
        input.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        input.setHint("Enter " + label);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setBackgroundResource(R.drawable.rounded_input);
        input.setPadding(16, 16, 16, 16);

        dimensionsContainer.addView(labelView);
        dimensionsContainer.addView(input);
        dimensionInputs.add(input);
    }

    private void calculatePerimeter() {
        String shape = spinnerShape.getSelectedItem().toString();
        double perimeter = 0;
        try {
            if (shape.equals("Rectangle")) {
                double length = parseInput(dimensionInputs.get(0));
                double width = parseInput(dimensionInputs.get(1));
                perimeter = 2 * (length + width);
            } else if (shape.equals("Circle")) {
                double radius = parseInput(dimensionInputs.get(0));
                perimeter = 2 * Math.PI * radius;
            } else if (shape.equals("Triangle")) {
                double a = parseInput(dimensionInputs.get(0));
                double b = parseInput(dimensionInputs.get(1));
                double c = parseInput(dimensionInputs.get(2));
                perimeter = a + b + c;
            }
            // Add more shapes as needed

            textPerimeterResult.setText(String.format("Perimeter: %.2f", perimeter));
        } catch (IllegalArgumentException e) {
            textPerimeterResult.setText("Perimeter: --");
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private double parseInput(EditText input) throws IllegalArgumentException {
        String valueStr = input.getText().toString().trim();
        if (TextUtils.isEmpty(valueStr)) {
            input.setError("Required");
            throw new IllegalArgumentException("Please fill all dimensions.");
        }
        double value = Double.parseDouble(valueStr);
        if (value < 0) {
            input.setError("Cannot be negative");
            throw new IllegalArgumentException("Dimension cannot be negative.");
        }
        return value;
    }

    private void copyPerimeterResult() {
        String perimeterResult = textPerimeterResult.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Perimeter", perimeterResult);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Perimeter copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void sharePerimeterResult() {
        String perimeterResult = textPerimeterResult.getText().toString();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, perimeterResult);
        startActivity(Intent.createChooser(shareIntent, "Share Perimeter Result"));
    }

    private void resetAll() {
        for (EditText input : dimensionInputs) {
            input.setText("");
            input.setError(null);
        }
        textPerimeterResult.setText("Perimeter: --");
    }
}