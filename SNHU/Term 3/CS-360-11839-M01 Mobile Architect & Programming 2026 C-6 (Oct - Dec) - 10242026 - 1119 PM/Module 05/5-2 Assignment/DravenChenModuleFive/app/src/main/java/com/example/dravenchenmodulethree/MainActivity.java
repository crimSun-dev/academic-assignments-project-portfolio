package com.example.dravenchenmodulethree;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // UI elements from activity_main.xml
    private EditText nameText;
    private TextView textGreeting;
    private Button buttonSayHello;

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

        // Look up the views once so every method can use them
        nameText = findViewById(R.id.nameText);
        textGreeting = findViewById(R.id.textGreeting);
        buttonSayHello = findViewById(R.id.buttonSayHello);

        // The button starts disabled (also set in the XML) and only turns on
        // once the user has typed a name
        buttonSayHello.setEnabled(false);

        // Watch nameText and enable or disable the button as the text changes
        nameText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Enable only when there is real text (spaces alone do not count)
                buttonSayHello.setEnabled(s != null && s.toString().trim().length() > 0);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });
    }

    /**
     * Called by buttonSayHello's android:onClick attribute.
     * Writes "Hello" plus the name from nameText into textGreeting.
     *
     * @param view the button that was clicked
     */
    public void SayHello(View view) {
        // Validation: stop if the views or the text are missing
        if (nameText == null || textGreeting == null) {
            return;
        }

        Editable content = nameText.getText();
        if (content == null) {
            return;
        }

        String name = content.toString().trim();
        if (name.isEmpty()) {
            return;
        }

        textGreeting.setText(getString(R.string.greeting, name));
    }
}
