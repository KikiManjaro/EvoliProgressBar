import com.intellij.openapi.options.Configurable;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Settings page under Settings > Tools > Eevee Progress Bar.
 *
 * <p>Lets the user pick a fixed Eeveelution (or Random) and the indeterminate scrolling
 * speed. Values are read from {@link EvoliSettingsState} on reset and written back on
 * apply; the pure validation lives in {@link EvoliSettings}.
 */
public class EvoliSettingsConfigurable implements Configurable {

    private JComboBox<String> evolutionCombo;
    private JSpinner speedSpinner;
    private JPanel panel;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "Eevee Progress Bar";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        evolutionCombo = new JComboBox<>();
        evolutionCombo.addItem(EvoliSettings.RANDOM_LABEL);
        for (String evolution : EvoliSettings.EVOLUTIONS) {
            evolutionCombo.addItem(evolution);
        }

        speedSpinner = new JSpinner(new SpinnerNumberModel(
                EvoliSettings.DEFAULT_SPEED,
                EvoliSettings.MIN_SPEED,
                EvoliSettings.MAX_SPEED,
                1));

        panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.anchor = GridBagConstraints.WEST;

        constraints.gridx = 0;
        constraints.gridy = 0;
        panel.add(new JLabel("Indeterminate evolution:"), constraints);
        constraints.gridx = 1;
        panel.add(evolutionCombo, constraints);

        constraints.gridx = 0;
        constraints.gridy = 1;
        panel.add(new JLabel("Scroll speed (1 = normal, 4 = fastest):"), constraints);
        constraints.gridx = 1;
        panel.add(speedSpinner, constraints);

        reset();
        return panel;
    }

    @Override
    public boolean isModified() {
        if (panel == null || evolutionCombo == null || speedSpinner == null) {
            return false;
        }
        EvoliSettings current = EvoliSettingsState.getInstance().getSettings();
        return !selectedEvolution().equals(current.getEvolution())
                || selectedSpeed() != current.getSpeed();
    }

    @Override
    public void apply() {
        if (panel == null || evolutionCombo == null || speedSpinner == null) {
            return;
        }
        EvoliSettingsState state = EvoliSettingsState.getInstance();
        state.setEvolutionName(selectedEvolution());
        state.setSpeed(selectedSpeed());
    }

    @Override
    public void reset() {
        if (panel == null || evolutionCombo == null || speedSpinner == null) {
            return;
        }
        EvoliSettings current = EvoliSettingsState.getInstance().getSettings();
        evolutionCombo.setSelectedItem(current.isRandom() ? EvoliSettings.RANDOM_LABEL : current.getEvolution());
        speedSpinner.setValue(current.getSpeed());
    }

    @Override
    public void disposeUIResources() {
        panel = null;
        evolutionCombo = null;
        speedSpinner = null;
    }

    private String selectedEvolution() {
        Object item = evolutionCombo.getSelectedItem();
        return item instanceof String
                ? EvoliSettings.normalizeEvolution((String) item)
                : EvoliSettings.RANDOM;
    }

    private int selectedSpeed() {
        Object value = speedSpinner.getValue();
        return value instanceof Number
                ? EvoliSettings.clampSpeed(((Number) value).intValue())
                : EvoliSettings.DEFAULT_SPEED;
    }
}
