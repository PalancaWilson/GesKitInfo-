package com.palancawilson.geskitinfo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.store.AppState;

public class PedidosFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LinearLayout list = view.findViewById(R.id.listPedidos);
        list.removeAllViews();
        for (LoanRequest r : AppState.get().requests) {
            TextView tv = new TextView(getContext());
            tv.setText(r.code + " • " + r.status + (r.atrasada ? " (ATRASADA)" : "") + "\n" + r.createdAt + " • " + r.requesterName);
            tv.setPadding(16, 16, 16, 16);
            tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 12;
            tv.setLayoutParams(lp);
            tv.setOnClickListener(v -> Toast.makeText(getContext(), "Detalhe: " + r.code, Toast.LENGTH_SHORT).show());
            list.addView(tv);
        }
    }
}
