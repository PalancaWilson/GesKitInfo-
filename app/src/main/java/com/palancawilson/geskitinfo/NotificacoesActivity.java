package com.palancawilson.geskitinfo;

import android.os.Bundle;
import android.widget.LinearLayout;

import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class NotificacoesActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notificacoes);
        bindHeader("Notificações");

        findViewById(R.id.btnClearNotificacoes).setOnClickListener(v -> {
            Repositories.get().clearNotifications();
            render();
            toast("Notificações limpas.");
        });

        findViewById(R.id.btnSimularLocalizacao).setOnClickListener(v -> simulateArrival());
    }

    private void simulateArrival() {
        com.palancawilson.geskitinfo.data.User user = Repositories.get().getCurrentUser();
        if (user == null) return;
        com.palancawilson.geskitinfo.data.LoanRequest target = null;
        for (com.palancawilson.geskitinfo.data.LoanRequest r : Repositories.get().requestsFor(user)) {
            if (r.isPending()) {
                target = r;
                break;
            }
        }
        if (target == null) {
            Repositories.get().addNotification(
                    "Encontra-se no ISPTEC. Não tem equipamentos por devolver.");
        } else {
            Repositories.get().addNotification(
                    "Encontra-se no ISPTEC (GPS/Wi-Fi): devolva " + target.code
                            + " no DTI até " + target.returnDeadline + ".");
        }
        render();
        toast("Notificação de localização gerada.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        LinearLayout list = findViewById(R.id.listNotificacoes);
        list.removeAllViews();
        if (Repositories.get().getNotifications().isEmpty()) {
            list.addView(makeCard(this, "Sem notificações.", "Os lembretes de devolução aparecerão aqui."));
            return;
        }
        for (String n : Repositories.get().getNotifications()) {
            list.addView(makeCard(this, n, ""));
        }
    }
}
