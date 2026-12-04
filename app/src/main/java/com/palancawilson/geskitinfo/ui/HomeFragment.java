package com.palancawilson.geskitinfo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.store.AppState;

public class HomeFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home_solicitante, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        var user = AppState.get().currentUser;
        if (user != null) tvGreeting.setText("Olá, " + user.name + "\n" + user.department);
    }
}
