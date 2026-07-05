package client;

import client.config.Config;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

/**
 * Guice module for configuring client-side dependencies.
 * <p>
 * Provides bindings for services and configuration objects used
 * throughout the client application.
 */
public class ClientModule extends AbstractModule {
    /**
     * Configures bindings for this module.
     * <p>
     * Additional services can be bound here if needed.
     */
    @Override
    protected void configure() {
        //We can bind other services here, if needed.
    }
    /**
     * Provides a singleton {@link Config} instance loaded from disk.
     * <p>
     * This ensures that the configuration is loaded once at application start
     * and reused throughout the client.
     *
     * @return the loaded {@link Config} instance
     */
    @Provides
    @Singleton
    public Config provideConfig() {
        //Load config from disk when the app starts and reuse it
        return Config.load();
    }
}
