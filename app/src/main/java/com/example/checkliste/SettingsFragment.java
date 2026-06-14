package com.example.checkliste;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    public static final String PREFS_NAME = "ChecklistPrefs";
    public static final String KEY_BUTTON_POSITION = "button_position";
    public static final String POSITION_TOP = "top";
    public static final String POSITION_BOTTOM = "bottom";

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String currentPosition = prefs.getString(KEY_BUTTON_POSITION, POSITION_TOP);

        RadioGroup radioGroup = view.findViewById(R.id.radioGroup_position);
        if (currentPosition.equals(POSITION_TOP)) {
            radioGroup.check(R.id.radio_top);
        } else {
            radioGroup.check(R.id.radio_bottom);
        }

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            SharedPreferences.Editor editor = prefs.edit();
            if (checkedId == R.id.radio_top) {
                editor.putString(KEY_BUTTON_POSITION, POSITION_TOP);
            } else if (checkedId == R.id.radio_bottom) {
                editor.putString(KEY_BUTTON_POSITION, POSITION_BOTTOM);
            }
            editor.apply();
        });
    }
}
