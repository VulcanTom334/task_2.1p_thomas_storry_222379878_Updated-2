package com.example.task_21p_thomas_storry_222379878;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.graphics.Color;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;



public class MainActivity extends AppCompatActivity {

    private Spinner sourceSpinner, destSpinner;
    private EditText inputEditText;
    private Button convertButton;
    private TextView resultTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sourceSpinner = findViewById(R.id.spinner_source);
        destSpinner = findViewById(R.id.spinner_destination);
        inputEditText = findViewById(R.id.et_input);
        convertButton = findViewById(R.id.btn_convert);
        resultTextView = findViewById(R.id.tv_result);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.all_units, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sourceSpinner.setAdapter(adapter);
        destSpinner.setAdapter(adapter);

        sourceSpinner.setSelection(0);
        destSpinner.setSelection(1);

        convertButton.setOnClickListener(v -> performConversion());

        sourceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateButtonColor(getCategoryFromUnit(sourceSpinner.getSelectedItem().toString()));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private String getCategoryFromUnit(String unitString)
    {
        if (unitString.startsWith("Currency:")) return "Currency";
        if (unitString.startsWith("Fuel:") || unitString.startsWith("Distance:")) return "Fuel efficiency and Distance";
        if (unitString.startsWith("Volume:")) return "Liquid Volume";
        if (unitString.startsWith("Temp:")) return "Temperature";
        return "Unknown";
    }

    private void updateButtonColor(String category)
    {
        int color;
        switch (category)
        {
            case "Currency": color = Color.parseColor("#2196F3"); break; // Blue
            case "Fuel Efficiency and Distance": color = Color.parseColor("#4CAF50"); break; // Green
            case "Liquid Volume": color = Color.parseColor("#FF9800"); break; // Orange
            case "Temperature": color = Color.parseColor("#E91E63"); break; // Pink
            default: color = Color.GRAY;
        }
        convertButton.setBackgroundColor(color);
    }

    private void performConversion()
    {
        String sourceFull = sourceSpinner.getSelectedItem().toString();
        String destFull = destSpinner.getSelectedItem().toString();

        String sourceUnit = sourceFull.substring(sourceFull.indexOf(":") + 2).trim();
        String destUnit = destFull.substring(destFull.indexOf(":") + 2).trim();

        String sourceCategory = getCategoryFromUnit(sourceFull);
        String destCategory = getCategoryFromUnit(destFull);

        String inputStr = inputEditText.getText().toString().trim();

        if (inputStr.isEmpty())
        {
            resultTextView.setText("Please enter a value");
            return;
        }

        double value;
        try
        {
            value = Double.parseDouble(inputStr);
        }
        catch (NumberFormatException e)
        {
            resultTextView.setText("Invalid number format");
            return;
        }

        if (sourceFull.equals(destFull))
        {
            resultTextView.setText("Same units -> " + value + " " + destUnit);
            return;
        }

        if (!sourceCategory.equals(destCategory))
        {
            resultTextView.setText("Cannot convert between different categories");
            return;
        }

        double result = convertValue(sourceCategory, sourceUnit, destUnit, value);

        if (Double.isNaN(result))
        {
            resultTextView.setText("Conversion not supported for these units");
        }
        else
        {
            resultTextView.setText(String.format("%.4f %s", result, destUnit));
        }
    }

    private double convertValue(String category, String source, String dest, double value)
    {
        switch (category)
        {
            case "Currency":
                return convertCurrency(source, dest, value);
            case "Fuel Efficiency and Distance":
                return convertFuelAndDistance(source,dest,value);
            case "Liquid Volume":
                return convertLiquidVolume(source, dest, value);
            case "Temperature":
                return convertTemperature(source, dest, value);
            default:
                return Double.NaN;

        }
    }

    private double convertCurrency(String source, String dest, double value)
    {
        double rateSource = getUsdRate(source);
        double rateDest = getUsdRate(dest);
        if (rateSource == 0 || rateDest == 0) return Double.NaN;
        double inUsd = value / rateSource;
        return inUsd * rateDest;
    }

    private double getUsdRate(String unit)
    {
        switch (unit)
        {
            case "USD": return 1.0;
            case "AUD": return 1.55;
            case "EUR": return 0.92;
            case "JPY": return 148.50;
            case "GBP": return 0.78;
            default: return 0.0;
        }
    }

    private double convertFuelAndDistance(String source, String dest, double value)
    {
        if ((source.equals("MPG") && dest.equals("km/L")) || (source.equals("km/L") && dest.equals("MPG")))
        {
            return source.equals("MPG") ? value * 0.425 : value / 0.425;
        }
        if ((source.equals("Nautical Mile") && dest.equals("Kilometer")) || (source.equals("Kilometer") && dest.equals("Nautical Mile")))
        {
            return source.equals("Nautical Mile") ? value * 1.852 : value / 1.852;
        }
        return Double.NaN;
    }

    private double convertLiquidVolume(String source, String dest, double value)
    {
        final double GALLON_TO_LITER = 3.785;
        if (source.equals("US Gallon") && dest.equals("Liter")) return value * GALLON_TO_LITER;
        if (source.equals("Liter") && dest.equals("US Gallon")) return value / GALLON_TO_LITER;
        return Double.NaN;
    }

    private double convertTemperature(String source, String dest, double value)
    {
        double celsius;
        switch (source)
        {
            case "Celsius": celsius = value; break;
            case "Fahrenheit": celsius = (value - 32) / 1.8; break;
            case "Kelvin": celsius = value - 273.15; break;
            default: return Double.NaN;
        }
        switch (dest)
        {
            case "Celsius": return celsius;
            case "Fahrenheit": return celsius * 1.8 + 32;
            case "Kelvin": return celsius + 273.15;
            default: return Double.NaN;
        }
    }
}