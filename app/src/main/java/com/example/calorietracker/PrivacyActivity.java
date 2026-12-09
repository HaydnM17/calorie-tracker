//Haydn McIntyre
//PROG1415 Final Project - Calorie Tracker
//privacy request: shown until the user agrees, then never again (the choice is saved in the Settings table).
//Settings also opens this screen in "view only" mode to read the policy again.

package com.example.calorietracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class PrivacyActivity extends AppCompatActivity {

    public static final String EXTRA_VIEW_ONLY = "viewOnly";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_privacy);
        //the green title goes up behind the status bar and the white button bar down behind the nav bar
        TextView txtTitle = findViewById(R.id.txtPrivacyTitle);
        View layoutAgree = findViewById(R.id.layoutAgree);
        int pad = txtTitle.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            txtTitle.setPadding(pad, pad + systemBars.top, pad, pad);
            layoutAgree.setPadding(pad, pad, pad, pad + systemBars.bottom);
            return insets;
        });
        //white status bar icons on the green title
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);

        CheckBox chkAgree = findViewById(R.id.chkAgree);
        Button btnAccept = findViewById(R.id.btnAccept);
        Button btnDecline = findViewById(R.id.btnDecline);
        Button btnClose = findViewById(R.id.btnClose);

        Helper helper = new Helper(this);

        if (getIntent().getBooleanExtra(EXTRA_VIEW_ONLY, false)) {
            //opened from Settings: just read it, and show when it was accepted
            chkAgree.setVisibility(View.GONE);
            btnAccept.setVisibility(View.GONE);
            btnDecline.setVisibility(View.GONE);
            findViewById(R.id.txtPrivacyIntro).setVisibility(View.GONE);
            btnClose.setVisibility(View.VISIBLE);
            btnClose.setOnClickListener(v -> finish());
            AppSettings s = helper.getSettings();
            if (s.privacyAccepted && s.acceptedOn != null) {
                TextView txtAcceptedOn = findViewById(R.id.txtAcceptedOn);
                txtAcceptedOn.setText(getString(R.string.privacy_accepted_on, Util.niceDateTime(s.acceptedOn)));
                txtAcceptedOn.setVisibility(View.VISIBLE);
            }
            return;
        }

        //Accept only works once the box is ticked
        chkAgree.setOnCheckedChangeListener((b, checked) -> btnAccept.setEnabled(checked));

        btnAccept.setOnClickListener(v -> {
            helper.setPrivacyAccepted(true); //recorded, so this screen isn't shown again
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        //declining saves nothing and closes the app, it asks again next time
        btnDecline.setOnClickListener(v -> finishAffinity());
    }
}
