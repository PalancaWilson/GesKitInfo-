package com.palancawilson.geskitinfo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.store.AppState;

public class LocaisFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_locais, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LinearLayout list = view.findViewById(R.id.listLocais);
        list.removeAllViews();
        for (var loc : AppState.get().locations) {
            TextView tv = new TextView(getContext());
            tv.setText(loc.name + "\nTipo: " + loc.type + " • " + loc.details + "\nCriado por: " + loc.creator);
            tv.setPadding(16, 16, 16, 16);
            tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 12;
            tv.setLayoutParams(lp);
            list.addView(tv);
        }
    }
}
