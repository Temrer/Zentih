package com.Temrer.MyTrello.View.Console.Lantern;


import com.Temrer.MyTrello.View.Console.Lantern.Events.Events;
import com.Temrer.MyTrello.View.Console.Lantern.Events.RefreshEvent;
import com.googlecode.lanterna.gui2.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.HashMap;

import com.googlecode.lanterna.gui2.*;
import java.util.regex.Pattern;

record inMap(Object type, String label, AbstractInteractableComponent<?> comp) {
    @Override
    public String toString() {
        return String.format("%s: %s", label, comp);
    }
}

public class FormBuilder {
    private Panel core;
    private Panel form;
    private List<inMap> inputMap = new ArrayList<>();

    // Constructor accepts 2D array
    public FormBuilder(List<FormField> args, Consumer<Map<String, Object>> submitAction, Runnable cancelAction) {
        this.core = new Panel();

        this.core.setLayoutManager(new GridLayout(2));

        for (FormField row : args ) {

            Object typeIndicator = row.type();
            String labelText = row.label();

            AbstractInteractableComponent<?> in;

            // --- Logic to pick component ---
            if (typeIndicator instanceof Integer) {
                TextBox tb = new TextBox();
                tb.setValidationPattern(Pattern.compile("[0-9]*"));
                in = tb;
            } else if (typeIndicator instanceof List<?>) {
                List<String> options = ((List<?>) typeIndicator).stream().map(Object::toString).toList();
                in = new ComboBox<String>(options);

            } else if (typeIndicator instanceof Boolean) {
                RadioBoxList<String> rb = new RadioBoxList<>();
                rb.addItem("Yes");
                rb.addItem("No");
                in = rb;
            }
            else {
                // Default: String -> Standard TextBox
                in = new TextBox();
            }

            inputMap.add(new inMap(typeIndicator, labelText, in));

            // Add to panel
            core.addComponent(new Label(labelText));
            core.addComponent(in);
        }
        Runnable internalSubmit = () -> {
            System.out.println("Submitting form...");
            Map<String, Object> data = this.getFormData(); // We can use 'this' safely here
            submitAction.accept(data); // Pass data to the user's callback
            System.out.println("Form processed!");
            Events.trigger(new RefreshEvent());
            System.out.println("Refresh Fired");
            cancelAction.run();
        };

        core.addComponent(new Button("Submit", internalSubmit));
        core.addComponent(new Button("Cancel", cancelAction));
    }
    /**
     * Extracts values from all UI components.
     * @return A map where Key = Label Name, Value = The user's input (String, Integer, or Boolean)
     */
    public Map<String, Object> getFormData() {
        Map<String, Object> results = new HashMap<>();

        for (inMap entry : inputMap) {
            String label = entry.label();
            Object comp = entry.comp(); // Assuming this is the component instance

            // --- CASE 1: It is a ComboBox (List) ---
            // We check the COMPONENT type, not just the entry type, to be safe.
            // Or if you trust your entry.type(), check that.
            if (comp instanceof ComboBox) {
                results.put(label, ((ComboBox<?>) comp).getSelectedIndex());
            }

            // --- CASE 2: It is a TextBox ---
            else if (comp instanceof TextBox) {
                String text = ((TextBox) comp).getText();

                // Check if this text box was meant to hold an Integer
                if (entry.type() instanceof Integer) {
                    // Parse it safely
                    try {
                        results.put(label, text.isEmpty() ? 0 : Integer.parseInt(text));
                    } catch (NumberFormatException e) {
                        // Fallback if user typed "abc" into a number field
                        results.put(label, 0);
                    }
                } else {
                    // Standard String
                    results.put(label, text);
                }
            }

            // --- CASE 3: It is a RadioBoxList ---
            else if (comp instanceof RadioBoxList) {
                RadioBoxList<String> rb = (RadioBoxList<String>) comp;
                String selected = rb.getCheckedItem();
                results.put(label, "Yes".equals(selected));
            }
        }
        return results;
    }

    public Panel getPanel() {
        return core;
    }

}