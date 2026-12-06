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

import com.palancawilson.geskitinfo.DevolverActivity;
import com.palancawilson.geskitinfo.LevantarActivity;
import com.palancawilson.geskitinfo.MainActivity;
import com.palancawilson.geskitinfo.NotificacoesActivity;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.RepassarActivity;
import com.palancawilson.geskitinfo.RequestDetailActivity;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

import java.util.List;

public class HomeFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home_solicitante, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.cardLevantar).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), LevantarActivity.class)));
        view.findViewById(R.id.cardDevolver).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), DevolverActivity.class)));
        view.findViewById(R.id.cardRepassar).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), RepassarActivity.class)));
        view.findViewById(R.id.cardMeusPedidos).setOnClickListener(v -> openPedidos());
        view.findViewById(R.id.tvVerTodos).setOnClickListener(v -> openPedidos());
        view.findViewById(R.id.btnVerNotificacoes).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NotificacoesActivity.class)));

        render();
    }

    private void openPedidos() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectTab(R.id.nav_pedidos);
        }
    }

    private void render() {
        View view = getView();
        if (view == null) return;

        User user = Repositories.get().getCurrentUser();
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        TextView tvDept = view.findViewById(R.id.tvGreetingDept);
        if (user != null) {
            tvGreeting.setText("Olá, " + user.name + "!");
            tvDept.setText(user.department);
        }

        List<LoanRequest> mine = Repositories.get().requestsFor(user);
        int pending = 0;
        int atrasados = 0;
        String nextReturn = null;
        for (LoanRequest r : mine) {
            if (r.isPending()) {
                pending++;
                if (r.atrasada) atrasados++;
                if (nextReturn == null) nextReturn = r.returnDeadline;
            }
        }
        ((TextView) view.findViewById(R.id.tvPendingCount)).setText(String.format("%02d", pending));
        TextView tvNext = view.findViewById(R.id.tvNextReturn);
        tvNext.setText(nextReturn != null
                ? "Próxima devolução: " + nextReturn
                : "Sem devoluções pendentes");

        LinearLayout list = view.findViewById(R.id.listRecent);
        list.removeAllViews();
        if (mine.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("Ainda não tem pedidos. Levante um equipamento para começar.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            empty.setPadding(0, dp(8), 0, dp(8));
            list.addView(empty);
        } else {
            int count = 0;
            for (LoanRequest r : mine) {
                list.addView(recentCard(r));
                if (++count >= 3) break;
            }
        }

        TextView tvAvisos = view.findViewById(R.id.tvAvisosSolicitante);
        if (atrasados > 0) {
            tvAvisos.setText("Tem " + atrasados + " pedido(s) atrasado(s). Devolva com urgência no DTI.");
            tvAvisos.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_atrasada));
            tvAvisos.setVisibility(View.VISIBLE);
        } else if (pending > 0) {
            tvAvisos.setText("Tem " + pending + " pedido(s) pendente(s) de devolução.");
            tvAvisos.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            tvAvisos.setVisibility(View.VISIBLE);
        } else {
            tvAvisos.setVisibility(View.GONE);
        }
    }

    private View recentCard(LoanRequest r) {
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
        StringBuilder body = new StringBuilder(summary(r));
        body.append("\nDevolver até ").append(r.returnDeadline);
        if (r.atrasada && r.isPending()) body.append("  •  ATRASADO");
        detail.setText(body.toString());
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
