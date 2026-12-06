package com.palancawilson.geskitinfo.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

public class NotificacoesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notificacoes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.tvMarcarLidas).setOnClickListener(v -> {
            Repositories.get().clearNotifications();
            render();
            Toast.makeText(getContext(), "Notificações marcadas como lidas.", Toast.LENGTH_SHORT).show();
        });
        view.findViewById(R.id.btnSimularLocalizacao).setOnClickListener(v -> simulateArrival());
        render();
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    private void simulateArrival() {
        User user = Repositories.get().getCurrentUser();
        if (user == null) return;
        LoanRequest target = null;
        for (LoanRequest r : Repositories.get().requestsFor(user)) {
            if (r.isPending()) {
                target = r;
                break;
            }
        }
        if (target == null) {
            Repositories.get().addNotification("Encontra-se no ISPTEC. Não tem equipamentos por devolver.");
        } else {
            Repositories.get().addNotification("Encontra-se no ISPTEC (GPS/Wi-Fi): devolva " + target.code
                    + " no DTI até " + target.returnDeadline + ".");
        }
        render();
        Toast.makeText(getContext(), "Notificação de localização gerada.", Toast.LENGTH_SHORT).show();
    }

    private void render() {
        View view = getView();
        if (view == null) return;
        LinearLayout list = view.findViewById(R.id.listNotificacoes);
        list.removeAllViews();
        if (Repositories.get().getNotifications().isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("Sem notificações. Os lembretes de devolução aparecerão aqui.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            empty.setBackgroundResource(R.drawable.bg_card);
            empty.setPadding(dp(16), dp(16), dp(16), dp(16));
            list.addView(empty);
            return;
        }
        for (String n : Repositories.get().getNotifications()) {
            list.addView(notificationCard(n));
        }
    }

    private View notificationCard(String message) {
        Context ctx = requireContext();
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);

        TextView dot = new TextView(ctx);
        dot.setText("•");
        dot.setTextColor(ContextCompat.getColor(ctx, R.color.gk_primary));
        dot.setTextSize(22f);
        dot.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT);
        dot.setLayoutParams(dotLp);
        card.addView(dot);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView msg = new TextView(ctx);
        msg.setText(message);
        msg.setTextColor(ContextCompat.getColor(ctx, R.color.gk_text));
        msg.setTextSize(14f);
        col.addView(msg);

        TextView meta = new TextView(ctx);
        meta.setText("Sistema · agora");
        meta.setTextColor(ContextCompat.getColor(ctx, R.color.gk_subtle));
        meta.setTextSize(11f);
        meta.setPadding(0, dp(4), 0, 0);
        col.addView(meta);

        card.addView(col);
        return card;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
