package com.palancawilson.geskitinfo.ui.common;
import com.palancawilson.geskitinfo.R;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

/**
 * Confirmação que resume o resultado de uma operação.
 */
public class FragmentoResultado extends FragmentoBase {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_HEADER = "header";
    public static final String EXTRA_LINES = "lines";
    public static final String EXTRA_ERROR = "error";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_resultado, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String header = (getArguments() != null ? getArguments().getString(EXTRA_HEADER) : null);
        vincularCabecalho(view, header != null ? header : "Resultado");

        boolean error = (getArguments() != null ? getArguments().getBoolean(EXTRA_ERROR, false) : false);
        TextView icon = requireView().findViewById(R.id.tvResultIcon);
        if (error) {
            icon.setText("✕");
            icon.setTextColor(requireContext().getColor(R.color.gk_atrasada));
            icon.setBackgroundResource(R.drawable.bg_icon_circle);
        }

        TextView title = requireView().findViewById(R.id.tvResultTitle);
        title.setText((getArguments() != null ? getArguments().getString(EXTRA_TITLE) : null) != null
                ? (getArguments() != null ? getArguments().getString(EXTRA_TITLE) : null) : "Operação realizada");

        TextView msg = requireView().findViewById(R.id.tvResultMessage);
        String m = (getArguments() != null ? getArguments().getString(EXTRA_MESSAGE) : null);
        msg.setText(m != null ? m : "");

        LinearLayout list = requireView().findViewById(R.id.listResultLines);
        String[] lines = (getArguments() != null ? getArguments().getStringArray(EXTRA_LINES) : null);
        if (lines == null || lines.length == 0) {
            list.setVisibility(android.view.View.GONE);
        } else {
            for (int i = 0; i < lines.length; i++) {
                list.addView(row(lines[i], i < lines.length - 1));
            }
        }

        requireView().findViewById(R.id.btnResultHome).setOnClickListener(v -> NavHostFragment.findNavController(this).navigate(R.id.action_resultado_to_main));
        requireView().findViewById(R.id.btnResultDone).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
    }

    private TextView row(String line, boolean divider) {
        TextView tv = new TextView(requireContext());
        int idx = line.indexOf(':');
        SpannableStringBuilder sb = new SpannableStringBuilder();
        if (idx > 0) {
            int s = sb.length();
            sb.append(line.substring(0, idx));
            sb.setSpan(new StyleSpan(Typeface.BOLD), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(":");
            sb.append(line.substring(idx + 1));
        } else {
            sb.append(line);
        }
        tv.setText(sb);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_text));
        tv.setTextSize(14f);
        tv.setPadding(0, dp(8), 0, dp(8));
        if (divider) {
            tv.setBackgroundColor(0x00000000);
        }
        tv.setGravity(Gravity.START);
        return tv;
    }
}
