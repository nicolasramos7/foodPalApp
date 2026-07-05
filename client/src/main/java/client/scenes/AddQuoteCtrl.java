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
package client.scenes;

import com.google.inject.Inject;

import client.utils.ServerUtils;
import commons.Person;
import commons.Quote;
import jakarta.ws.rs.WebApplicationException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;

/**
 * Controller for the "Add Quote" scene.
 * <p>
 * Allows users to add a quote for a person by providing first name, last name,
 * and the quote text. Handles input, validation, and interaction with the server.
 */
public class AddQuoteCtrl {

    /** Utility class for interacting with the server. */
    private final ServerUtils server;

    /** Main controller to handle scene switching. */
    private final MainCtrl mainCtrl;

    /** TextField for the person's first name. */
    @FXML
    private TextField firstName;

    /** TextField for the person's last name. */
    @FXML
    private TextField lastName;

    /** TextField for the quote text. */
    @FXML
    private TextField quote;

    /**
     * Constructor with dependency injection.
     *
     * @param server   the server utility for backend communication
     * @param mainCtrl the main controller for scene management
     */
    @Inject
    public AddQuoteCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;
        this.server = server;
    }

    /**
     * Cancels the quote addition and returns to the overview scene.
     * Clears all input fields.
     */
    public void cancel() {
        clearFields();
        mainCtrl.showOverview();
    }

    /**
     * Confirms the quote addition and sends it to the server.
     * Displays an error alert if the server call fails.
     */
    public void ok() {
        try {
            server.addQuote(getQuote());
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return;
        }

        clearFields();
        mainCtrl.showOverview();
    }

    /**
     * Constructs a Quote object from the input fields.
     *
     * @return a Quote containing the entered person and text
     */
    private Quote getQuote() {
        var p = new Person(firstName.getText(), lastName.getText());
        var q = quote.getText();
        return new Quote(p, q);
    }

    /**
     * Clears all text input fields in the form.
     */
    private void clearFields() {
        firstName.clear();
        lastName.clear();
        quote.clear();
    }

    /**
     * Handles key press events for the form.
     * <p>
     * ENTER submits the form, ESCAPE cancels the form.
     *
     * @param e the key event triggered by the user
     */
    public void keyPressed(KeyEvent e) {
        switch (e.getCode()) {
            case ENTER:
                ok();
                break;
            case ESCAPE:
                cancel();
                break;
            default:
                break;
        }
    }
}
