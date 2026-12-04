package org.example.ui;

import javafx.util.StringConverter;
import org.example.model.Animal;

public final class AnimalComboBoxAdapter extends StringConverter<Animal> {
    @Override public String toString(Animal animal) {
        if (animal == null) return "";
        String brinco = animal.getBrinco();
        return brinco == null || brinco.isBlank() ? animal.getNome() : animal.getNome() + " · " + brinco;
    }

    @Override public Animal fromString(String value) {
        return null;
    }
}
