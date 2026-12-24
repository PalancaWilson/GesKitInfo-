package com.palancawilson.geskitinfo.ui.locais;
import com.palancawilson.geskitinfo.R;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

/**
 * Confirmação de que um local foi registado ou atualizado.
 */
public class FragmentoLocalAtualizado extends FragmentoBase {

    public static final String EXTRA_NAME = "local_name";
    public static final String EXTRA_DETAILS = "local_details";
    public static final String EXTRA_IS_NEW = "local_is_new";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_local_atualizado, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Gerir locais");

        boolean isNew = (getArguments() != null ? getArguments().getBoolean(EXTRA_IS_NEW, false) : false);
        ((TextView) view.findViewById(R.id.tvLocalTitulo))
                .setText(isNew ? "Local adicionado" : "Local atualizado");
        ((TextView) view.findViewById(R.id.tvLocalMsg)).setText(isNew
                ? "O novo local foi registado com sucesso."
                : "Os dados do local foram guardados com sucesso.");
        ((TextView) view.findViewById(R.id.tvLocalName))
                .setText((getArguments() != null ? getArguments().getString(EXTRA_NAME) : null));
        ((TextView) view.findViewById(R.id.tvLocalDetails))
                .setText((getArguments() != null ? getArguments().getString(EXTRA_DETAILS) : null));

        view.findViewById(R.id.btnLocalVoltar).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
    }
}
