package com.palancawilson.geskitinfo.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.RequestDetailActivity;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

import java.util.ArrayList;
import java.util.List;

public class PedidosFragment extends Fragment {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_PENDING = 1;
    private static final int FILTER_RETURNED = 2;
    private static final int FILTER_FORWARDED = 3;

    private int filter = FILTER_ALL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.chipTodos).setOnClickListener(v -> setFilter(FILTER_ALL));
        view.findViewById(R.id.chipPendentes).setOnClickListener(v -> setFilter(FILTER_PENDING));
        view.findViewById(R.id.chipDevolvidos).setOnClickListener(v -> setFilter(FILTER_RETURNED));
        view.findViewById(R.id.chipRepassado).setOnClickListener(v -> setFilter(FILTER_FORWARDED));
        render();
    }

    private void setFilter(int f) {
        filter = f;
        render();
    }

    private void render() {
        View view = getView();
        if (view == null) return;

        User user = Repositories.get().getCurrentUser();
        boolean tecnico = user != null && user.role == User.Role.TECNICO;

        TextView title = view.findViewById(R.id.tvPedidosTitle);
        title.setText(tecnico ? "Histórico" : "Pedidos");

        List<LoanRequest> all = tecnico
                ? new ArrayList<>(Repositories.get().getRequests())
                : Repositories.get().requestsFor(user);

        int pending = 0, returned = 0, forwarded = 0;
        for (LoanRequest r : all) {
            if (r.isPending()) pending++;
            if (r.status == LoanRequest.Status.DEVOLVIDO || r.status == LoanRequest.Status.ARQUIVADO) returned++;
            if (r.status == LoanRequest.Status.REPASSADO || (r.forwardedToName != null)) forwarded++;
        }

        ((TextView) view.findViewById(R.id.chipTodos)).setText("Todos " + all.size());
        ((TextView) view.findViewById(R.id.chipPendentes)).setText("Pendentes " + pending);
        ((TextView) view.findViewById(R.id.chipDevolvidos)).setText("Devolvidos " + returned);
        ((TextView) view.findViewById(R.id.chipRepassado)).setText("Repassado " + forwarded);

        styleChip(view.findViewById(R.id.chipTodos), filter == FILTER_ALL);
        styleChip(view.findViewById(R.id.chipPendentes), filter == FILTER_PENDING);
        styleChip(view.findViewById(R.id.chipDevolvidos), filter == FILTER_RETURNED);
        styleChip(view.findViewById(R.id.chipRepassado), filter == FILTER_FORWARDED);

        TextView subtitle = view.findViewById(R.id.tvPedidosSubtitle);
        subtitle.setText(tecnico ? "Todos os pedidos do sistema" : "Pedidos sob a sua responsabilidade");

        LinearLayout list = view.findViewById(R.id.listPedidos);
        list.removeAllViews();

        int shown = 0;
        for (LoanRequest r : all) {
            if (!matches(r)) continue;
            list.addView(card(r));
            shown++;
        }
        if (shown == 0) {
            TextView empty = new TextView(requireContext());
            empty.setText("Sem pedidos para este filtro.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            empty.setBackgroundResource(R.drawable.bg_card);
            empty.setPadding(dp(16), dp(16), dp(16), dp(16));
            list.addView(empty);
        }
    }

    private boolean matches(LoanRequest r) {
        switch (filter) {
            case FILTER_PENDING:
                return r.isPending();
            case FILTER_RETURNED:
                return r.status == LoanRequest.Status.DEVOLVIDO || r.status == LoanRequest.Status.ARQUIVADO;
            case FILTER_FORWARDED:
                return r.status == LoanRequest.Status.REPASSADO || r.forwardedToName != null;
            default:
                return true;
        }
    }

    private void styleChip(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.gk_primary)));
            chip.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_outline);
            chip.setBackgroundTintList(null);
            chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
        }
    }

    private View card(LoanRequest r) {
        Context ctx = requireContext();
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView code = new TextView(ctx);
        code.setText(r.code);
        code.setTextSize(15f);
        code.setTypeface(Typeface.DEFAULT_BOLD);
        code.setTextColor(ContextCompat.getColor(ctx, R.color.gk_text));
        code.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(code);

        TextView chip = new TextView(ctx);
        chip.setTextSize(10f);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setPadding(dp(10), dp(4), dp(10), dp(4));
        chip.setBackgroundResource(R.drawable.bg_chip);
        applyChip(chip, r);
        top.addView(chip);
        card.addView(top);

        TextView detail = new TextView(ctx);
        detail.setText(summary(r) + "\n" + r.requesterName + " • " + r.department
                + "\nDevolver até " + r.returnDeadline
                + (r.forwardedToName != null ? " · Repassado a " + r.forwardedToName : ""));
        detail.setTextSize(13f);
        detail.setTextColor(ContextCompat.getColor(ctx, R.color.gk_muted));
        detail.setPadding(0, dp(6), 0, 0);
        card.addView(detail);

        card.setOnClickListener(v -> {
            Intent i = new Intent(getActivity(), RequestDetailActivity.class);
            i.putExtra(RequestDetailActivity.EXTRA_REQUEST_CODE, r.code);
            startActivity(i);
        });
        return card;
    }

    private String summary(LoanRequest r) {
        StringBuilder sb = new StringBuilder();
        for (RequestItem it : r.items) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(it.equipment.name);
        }
        return sb.length() == 0 ? "Sem equipamentos" : sb.toString();
    }

    private void applyChip(TextView chip, LoanRequest r) {
        int bg;
        int fg;
        if (r.atrasada && r.isPending()) {
            bg = R.color.gk_atrasada_bg;
            fg = R.color.gk_atrasada;
        } else {
            switch (r.status) {
                case DEVOLVIDO:
                    bg = R.color.gk_devolvido_bg;
                    fg = R.color.gk_devolvido;
                    break;
                case REPASSADO:
                    bg = R.color.gk_repassado_bg;
                    fg = R.color.gk_repassado;
                    break;
                case ARQUIVADO:
                    bg = R.color.gk_arquivado_bg;
                    fg = R.color.gk_arquivado;
                    break;
                default:
                    bg = R.color.gk_pendente_bg;
                    fg = R.color.gk_pendente;
            }
        }
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bg)));
        chip.setTextColor(ContextCompat.getColor(requireContext(), fg));
        chip.setText(r.atrasada && r.isPending() ? "ATRASADO" : String.valueOf(r.status));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
