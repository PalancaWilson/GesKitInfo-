package com.palancawilson.geskitinfo.ui;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

public class LocaisFragment extends Fragment {

    private static final String[] TYPES = {"GPS", "Wi-Fi"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_locais, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btnAddLocal).setOnClickListener(v -> showEditor(null, -1));
        render();
    }

    private void render() {
        View view = getView();
        if (view == null) return;

        LinearLayout list = view.findViewById(R.id.listLocais);
        list.removeAllViews();
        if (Repositories.get().getLocations().isEmpty()) {
            list.addView(card("Sem locais registados.", "Adicione locais para activar lembretes."));
            return;
        }

        for (int i = 0; i < Repositories.get().getLocations().size(); i++) {
            AppLocation loc = Repositories.get().getLocations().get(i);
            final int idx = i;
            String body = "Tipo: " + loc.type + " • " + loc.details + "\nCriado por: " + loc.creator;
            TextView tv = card(loc.name, body);
            tv.setOnClickListener(v -> showEditor(loc, idx));
            list.addView(tv);
        }
    }

    private void showEditor(@Nullable AppLocation existing, int index) {
        LinearLayout box = new LinearLayout(requireContext());
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, 0);

        EditText name = new EditText(requireContext());
        name.setHint("Nome do local");
        name.setInputType(InputType.TYPE_CLASS_TEXT);
        box.addView(name);

        TextView typeLabel = new TextView(requireContext());
        typeLabel.setText("Tipo de coordenadas");
        box.addView(typeLabel);

        Spinner type = new Spinner(requireContext());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, TYPES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type.setAdapter(adapter);
        box.addView(type);

        EditText details = new EditText(requireContext());
        details.setHint("GPS: [lat, lon, raio]  |  Wi-Fi: SSIDs separados por vírgula");
        details.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        details.setMinLines(2);
        box.addView(details);

        if (existing != null) {
            name.setText(existing.name);
            type.setSelection(existing.type.equals("Wi-Fi") ? 1 : 0);
            details.setText(existing.details);
        }

        AlertDialog.Builder b = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? "Adicionar local" : "Editar local")
                .setView(box)
                .setPositiveButton("Guardar", (d, w) -> {
                    String n = name.getText().toString().trim();
                    String t = type.getSelectedItem().toString();
                    String det = details.getText().toString().trim();
                    if (n.isEmpty()) {
                        toast("O nome do local é obrigatório.");
                        return;
                    }
                    String creator = Repositories.get().getCurrentUser() != null
                            ? Repositories.get().getCurrentUser().name : "DTI";
                    AppLocation loc = new AppLocation(n, t, det.isEmpty() ? "—" : det, creator);
                    if (existing == null) {
                        Repositories.get().saveLocation(-1, loc);
                    } else if (index >= 0 && index < Repositories.get().getLocations().size()) {
                        Repositories.get().saveLocation(index, loc);
                    }
                    Repositories.get().addNotification("Local '" + n + "' guardado por " + creator + ".");
                    render();
                    android.content.Intent i = new android.content.Intent(requireContext(),
                            com.palancawilson.geskitinfo.LocalAtualizadoActivity.class);
                    i.putExtra(com.palancawilson.geskitinfo.LocalAtualizadoActivity.EXTRA_NAME, n);
                    i.putExtra(com.palancawilson.geskitinfo.LocalAtualizadoActivity.EXTRA_DETAILS,
                            t + " • " + (det.isEmpty() ? "—" : det));
                    i.putExtra(com.palancawilson.geskitinfo.LocalAtualizadoActivity.EXTRA_IS_NEW,
                            existing == null);
                    startActivity(i);
                })
                .setNegativeButton("Cancelar", null);

        if (existing != null) {
            b.setNeutralButton("Excluir", (d, w) -> {
                if (index >= 0 && index < Repositories.get().getLocations().size()) {
                    Repositories.get().deleteLocation(index);
                    render();
                    toast("Local excluído.");
                }
            });
        }
        b.show();
    }

    private TextView card(String title, String body) {
        TextView tv = new TextView(getContext());
        android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder();
        int s = sb.length();
        sb.append(title);
        sb.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                s, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append("\n").append(body);
        tv.setText(sb);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        tv.setPadding(pad, pad, pad, pad);
        tv.setTextColor(getResources().getColor(R.color.gk_text, null));
        tv.setTextSize(14f);
        tv.setLineSpacing(4f, 1f);
        tv.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void toast(String msg) {
        android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show();
    }
}
