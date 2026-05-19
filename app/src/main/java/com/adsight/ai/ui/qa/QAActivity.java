package com.adsight.ai.ui.qa;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.adsight.ai.databinding.ActivityQaBinding;

public class QAActivity extends AppCompatActivity {

    private ActivityQaBinding binding;
    private QAViewModel viewModel;
    private MessageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        // Android 16 predictive-back compatible
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(QAViewModel.class);
        adapter   = new MessageAdapter();

        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        binding.rvMessages.setLayoutManager(lm);
        binding.rvMessages.setAdapter(adapter);

        viewModel.getMessages().observe(this, messages -> {
            adapter.submitList(messages);
            if (!messages.isEmpty())
                binding.rvMessages.smoothScrollToPosition(messages.size() - 1);
        });

        viewModel.isTyping().observe(this, typing ->
                binding.tvTyping.setVisibility(typing ? View.VISIBLE : View.GONE));

        binding.btnSend.setOnClickListener(v -> sendMessage());
        binding.etInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND ||
               (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                && event.getAction() == KeyEvent.ACTION_DOWN)) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void sendMessage() {
        String text = binding.etInput.getText() != null
                ? binding.etInput.getText().toString().trim() : "";
        if (!text.isEmpty()) {
            binding.etInput.setText("");
            viewModel.sendMessage(text);
        }
    }
}
