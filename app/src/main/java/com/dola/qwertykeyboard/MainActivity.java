package com.dola.qwertykeyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;

import java.lang.reflect.Method;

/**
 * Helper screen: enable the IME in system settings and pick it as the current keyboard.
 * Setting the default keyboard always requires user action (Android does not allow
 * third-party apps to change the default IME directly), so this screen drives the
 * user through the two required system steps.
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnEnable = findViewById(R.id.btnEnable);
        Button btnSelect = findViewById(R.id.btnSelect);

        // Step 1: open the system "Enable keyboards" list.
        btnEnable.setOnClickListener(v ->
                startActivity(new Intent("android.settings.INPUT_METHOD_SETTINGS")));

        // Step 2: open the keyboard chooser so the user can make this one default.
        btnSelect.setOnClickListener(v -> showKeyboardPicker());
    }

    private void showKeyboardPicker() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        try {
            Method m = InputMethodManager.class.getDeclaredMethod("showInputMethodPicker");
            m.invoke(imm);
        } catch (Exception e) {
            // Fallback: send the user to the IME settings list where they can also switch default.
            startActivity(new Intent("android.settings.INPUT_METHOD_SETTINGS"));
        }
    }
}
