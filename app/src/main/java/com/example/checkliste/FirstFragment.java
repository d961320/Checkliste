package com.example.checkliste;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.checkliste.databinding.FragmentFirstBinding;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private int currentStep = 0;
    private int currentSubItemIndex = -1; // -1 betyder vi viser overskriften/intro
    private boolean isSingleStepMode = false;

    // Liste over hovedpunkter i tjeklisten
    private final int[] checklistSteps = {
            R.string.step_cockpit_check,
            R.string.step_starting_engine,
            R.string.step_taxi,
            R.string.step_engine_check,
            R.string.step_before_take_off,
            R.string.step_line_up,
            R.string.step_take_off,
            R.string.step_climb,
            R.string.step_cruise,
            R.string.step_descend,
            R.string.step_after_landing,
            R.string.step_engine_shut_down
    };

    // Liste over underpunkter til hver hovedpunkt
    private final int[] checklistSubItems = {
            R.string.items_cockpit_check,
            R.string.items_starting_engine,
            R.string.items_taxi,
            R.string.items_engine_check,
            R.string.items_before_take_off,
            R.string.items_line_up,
            R.string.items_take_off,
            R.string.items_climb,
            R.string.items_cruise,
            R.string.items_descend,
            R.string.items_after_landing,
            R.string.items_engine_shut_down
    };

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        applySettings();
        updateStepDisplay();

        // Knap til at skifte visningstilstand
        binding.buttonToggleMode.setOnClickListener(v -> {
            isSingleStepMode = !isSingleStepMode;
            currentSubItemIndex = -1; // Nulstil når vi skifter mode
            
            if (isSingleStepMode) {
                binding.buttonToggleMode.setText(R.string.mode_full_list);
            } else {
                binding.buttonToggleMode.setText(R.string.mode_single_step);
            }
            updateStepDisplay();
        });

        View.OnClickListener nextClickListener = v -> {
            if (isSingleStepMode) {
                handleNextSingleStep();
            } else {
                handleNextFullStep();
            }
        };

        binding.buttonFirstTop.setOnClickListener(nextClickListener);
        binding.buttonFirstBottom.setOnClickListener(nextClickListener);
    }

    private void applySettings() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE);
        String position = prefs.getString(SettingsFragment.KEY_BUTTON_POSITION, SettingsFragment.POSITION_TOP);

        if (position.equals(SettingsFragment.POSITION_TOP)) {
            binding.buttonFirstTop.setVisibility(View.VISIBLE);
            binding.buttonFirstBottom.setVisibility(View.GONE);
        } else {
            binding.buttonFirstTop.setVisibility(View.GONE);
            binding.buttonFirstBottom.setVisibility(View.VISIBLE);
        }
    }

    private void handleNextFullStep() {
        if (currentStep < checklistSteps.length - 1) {
            currentStep++;
            updateStepDisplay();
        } else {
            navigateToFinish();
        }
    }

    private void handleNextSingleStep() {
        String[] items = getString(checklistSubItems[currentStep]).split("\n");
        
        if (currentSubItemIndex < items.length - 1) {
            currentSubItemIndex++;
            updateStepDisplay();
        } else {
            // Færdig med underpunkter for dette trin
            if (currentStep < checklistSteps.length - 1) {
                currentStep++;
                currentSubItemIndex = 0; // Start på første punkt i næste kategori
                updateStepDisplay();
            } else {
                navigateToFinish();
            }
        }
    }

    private void navigateToFinish() {
        NavHostFragment.findNavController(FirstFragment.this)
                .navigate(R.id.action_FirstFragment_to_SecondFragment);
    }

    private void updateStepDisplay() {
        String title = getString(checklistSteps[currentStep]).toUpperCase();
        String body;

        if (isSingleStepMode) {
            String[] items = getString(checklistSubItems[currentStep]).split("\n");
            if (currentSubItemIndex == -1) {
                body = getString(R.string.intro_start_single_mode);
            } else {
                body = items[currentSubItemIndex].trim();
            }
        } else {
            body = getString(checklistSubItems[currentStep]);
        }

        // Brug format-streng for at undgå Lint fejl i release builds
        binding.textviewFirst.setText(getString(R.string.checklist_display_format, title, body));
        
        // Opdater knaptekst på begge knapper (kun den synlige ses)
        int buttonTextRes = (currentStep == checklistSteps.length - 1 && 
            (!isSingleStepMode || currentSubItemIndex == getString(checklistSubItems[currentStep]).split("\n").length - 1)) 
            ? R.string.second_fragment_label : R.string.next;
            
        binding.buttonFirstTop.setText(buttonTextRes);
        binding.buttonFirstBottom.setText(buttonTextRes);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
