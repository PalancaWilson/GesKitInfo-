package com.palancawilson.geskitinfo.data.repository;

import com.palancawilson.geskitinfo.data.remote.ConfiguracaoRemota;
import com.palancawilson.geskitinfo.data.remote.RepositorioRemoto;

/** Ponto único de obtenção do repositório. */
public final class Repositorios {

    private static volatile RepositorioGesKit repository;

    private Repositorios() {
    }

    public static RepositorioGesKit get() {
        if (repository == null) {
            synchronized (Repositorios.class) {
                if (repository == null) {
                    repository = ConfiguracaoRemota.USE_REMOTE
                            ? new RepositorioRemoto() : new RepositorioLocal();
                }
            }
        }
        return repository;
    }

    /** Permite injectar outra implementação (backend real, testes, etc.). */
    public static void setRepository(RepositorioGesKit newRepository) {
        repository = newRepository;
    }
}
