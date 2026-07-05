/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import com.google.inject.Injector;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.util.Builder;
import javafx.util.BuilderFactory;
import javafx.util.Callback;
import javafx.util.Pair;
/**
 * Utility class for loading FXML files with Google Guice dependency injection.
 * <p>
 * Provides methods to load an FXML file and automatically inject controllers
 * using the provided {@link Injector}.
 */
public class MyFXML {

    private Injector injector;
    /**
     * Constructs a MyFXML loader with the given Guice injector.
     *
     * @param injector the Guice injector used to create controllers
     */
    public MyFXML(Injector injector) {
        this.injector = injector;
    }
    /**
     * Loads an FXML file and returns a pair of the controller and the root node.
     *
     * @param <T>   the type of the controller
     * @param c     the controller class
     * @param parts the path segments to the FXML file
     * @return a {@link javafx.util.Pair} of the controller and
     * root {@link javafx.scene.Parent} node
     * @throws RuntimeException if the FXML file cannot be loaded
     */
    public <T> Pair<T, Parent> load(Class<T> c, String... parts) {
        try {
            var loader = new FXMLLoader(getLocation(parts), null, null,
                    new MyFactory(), StandardCharsets.UTF_8);
            Parent parent = loader.load();
            T ctrl = loader.getController();
            return new Pair<>(ctrl, parent);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * Resolves the URL of an FXML file from path segments.
     *
     * @param parts the path segments
     * @return the URL of the FXML file
     */
    private URL getLocation(String... parts) {
        var path = Path.of("", parts).toString();
        return MyFXML.class.getClassLoader().getResource(path);
    }
    /**
     * BuilderFactory and Callback implementation to allow Guice to create
     * controller instances for FXML files.
     */
    private class MyFactory implements BuilderFactory, Callback<Class<?>, Object> {

        @Override
        @SuppressWarnings("rawtypes")
        public Builder<?> getBuilder(Class<?> type) {
            return new Builder() {
                @Override
                public Object build() {
                    return injector.getInstance(type);
                }
            };
        }

        @Override
        public Object call(Class<?> type) {
            return injector.getInstance(type);
        }
    }
}