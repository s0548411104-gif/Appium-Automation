package appuim.project.pages;

/**
 * Main Settings menu items we use in the assignment.
 */
public enum SettingsMainMenuItem {

    ABOUT_DEVICE(new String[]{
            "About emulated device",
            "About phone",
            "About device"
    });

    private final String[] visibleTexts;

    SettingsMainMenuItem(String[] visibleTexts) {
        this.visibleTexts = visibleTexts;
    }

    public String[] getVisibleTexts() {
        return visibleTexts;
    }
}