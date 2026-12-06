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

import com.palancawilson.geskitinfo.MainActivity;
import com.palancawilson.geskitinfo.NotificacoesActivity;
import com.palancawilson.geskitinfo.NovoPedidoActivity;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ReceberDevolucaoActivity;
import com.palancawilson.geskitinfo.RequestDetailActivity;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

public class HomeTecnicoFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home_tecnico, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.cardRegistar).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NovoPedidoActivity.class)));
        view.findViewById(R.id.cardReceber).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ReceberDevolucaoActivity.class)));
        view.findViewById(R.id.cardGerirLocais).setOnClickListener(v -> selectTab(R.id.nav_locais));
        view.findViewById(R.id.cardHistorico).setOnClickListener(v -> selectTab(R.id.nav_pedidos));
        view.findViewById(R.id.tvVerTodosTec).setOnClickListener(v -> selectTab(R.id.nav_pedidos));
        view.findViewById(R.id.btnHomeNotificacoes).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NotificacoesActivity.class)));

        render();
    }

    private void selectTab(int id) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectTab(id);
        }
    }

    private void render() {
        View view = getView();
        if (view == null) return;

        User user = Repositories.get().getCurrentUser();
        TextView tvGreeting = view.findViewById(R.id.tvGreetingTec);
        if (user != null) tvGreeting.setText("Olá, " + user.name + "!");
        TextView tvDept = view.findViewById(R.id.tvDeptTec);
        if (user != null) tvDept.setText("Técnico " + user.department + " · ISPTEC");

        int pendentes = 0, atrasados = 0, devolvidos = 0;
        for (LoanRequest r : Repositories.get().getRequests()) {
            if (r.isPending()) pendentes++;
            if (r.atrasada && r.isPending()) atrasados++;
            if (r.status == LoanRequest.Status.DEVOLVIDO || r.status == LoanRequest.Status.ARQUIVADO) devolvidos++;
        }
        ((TextView) view.findViewById(R.id.tvStatPendentes)).setText(String.valueOf(pendentes));
        ((TextView) view.findViewById(R.id.tvStatAtrasados)).setText(String.valueOf(atrasados));
        ((TextView) view.findViewById(R.id.tvStatDevolvidos)).setText(String.valueOf(devolvidos));

        LinearLayout list = view.findViewById(R.id.listRecentTec);
        list.removeAllViews();
        int count = 0;
        for (int i = Repositories.get().getRequests().size() - 1; i >= 0 && count < 3; i--, count++) {
            list.addView(recentCard(Repositories.get().getRequests().get(i)));
        }
        if (Repositories.get().getRequests().isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("Ainda não existem pedidos registados.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            list.addView(empty);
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
        detail.setText(summary(r) + "\n" + r.requesterName + " • " + r.department);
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
