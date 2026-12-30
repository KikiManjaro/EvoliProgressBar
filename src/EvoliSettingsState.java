import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Persists the indeterminate bar settings in {@code EvoliProgressBarSettings.xml}.
 *
 * <p>The public fields are the XML-serialised contract. Every read goes through
 * {@link EvoliSettings}, and {@link #loadState} re-normalises the fields, so an unknown
 * evolution name or an out-of-range speed in a hand-edited XML file is repaired on load.
 */
@State(
        name = "EvoliProgressBarSettings",
        storages = @Storage("EvoliProgressBarSettings.xml")
)
public class EvoliSettingsState implements PersistentStateComponent<EvoliSettingsState> {

    public String evolutionName = EvoliSettings.RANDOM;
    public int speed = EvoliSettings.DEFAULT_SPEED;

    public EvoliSettings getSettings() {
        return new EvoliSettings(evolutionName, speed);
    }

    public void setSettings(EvoliSettings settings) {
        EvoliSettings value = settings != null
                ? settings
                : new EvoliSettings(EvoliSettings.RANDOM, EvoliSettings.DEFAULT_SPEED);
        this.evolutionName = value.getEvolution();
        this.speed = value.getSpeed();
    }

    public void setEvolutionName(String evolutionName) {
        this.evolutionName = EvoliSettings.normalizeEvolution(evolutionName);
    }

    public void setSpeed(int speed) {
        this.speed = EvoliSettings.clampSpeed(speed);
    }

    @Nullable
    @Override
    public EvoliSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull EvoliSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
        this.evolutionName = EvoliSettings.normalizeEvolution(this.evolutionName);
        this.speed = EvoliSettings.clampSpeed(this.speed);
    }

    public static EvoliSettingsState getInstance() {
        return ApplicationManager.getApplication().getService(EvoliSettingsState.class);
    }
}
