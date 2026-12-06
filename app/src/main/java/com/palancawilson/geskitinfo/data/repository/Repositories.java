package com.palancawilson.geskitinfo.data.repository;

/**
 * Ponto único de obtenção do repositório.
 *
 * <p>Hoje devolve a implementação local. No futuro, para ligar ao backend:</p>
 * <pre>
 * Repositories.setRepository(new RemoteRepository(apiService, new LocalRepository()));
 * </pre>
 * <p>sem alterar os ecrãs, que apenas conhecem {@link GesKitRepository}.</p>
 */
public final class Repositories {

    private static volatile GesKitRepository repository;

    private Repositories() {
    }

    public static GesKitRepository get() {
        if (repository == null) {
            synchronized (Repositories.class) {
                if (repository == null) {
                    repository = new LocalRepository();
                }
            }
        }
        return repository;
    }

    /** Permite injectar outra implementação (backend real, testes, etc.). */
    public static void setRepository(GesKitRepository newRepository) {
        repository = newRepository;
    }
}
