package com.palancawilson.geskitinfo.data.repository;

/**
 * Ponto único de obtenção do repositório.
 *
 * <p>Hoje devolve a implementação local. No futuro, para ligar ao backend:</p>
 * <pre>
 * Repositorios.setRepository(new RemoteRepository(apiService, new RepositorioLocal()));
 * </pre>
 * <p>sem alterar os ecrãs, que apenas conhecem {@link RepositorioGesKit}.</p>
 */
public final class Repositorios {

    private static volatile RepositorioGesKit repository;

    private Repositorios() {
    }

    public static RepositorioGesKit get() {
        if (repository == null) {
            synchronized (Repositorios.class) {
                if (repository == null) {
                    repository = new RepositorioLocal();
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
