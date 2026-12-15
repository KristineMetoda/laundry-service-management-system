package view;

import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;
import view.components.UITheme;

public class ScreenManager extends JPanel {

    // NAVIGATION COMPONENTS
    private final CardLayout ScreenLayout;
    private final Map<String, JPanel> Screens;

    // CURRENT SCREEN
    private String CurrentScreen;

    // CONSTRUCTOR
    public ScreenManager() {

        ScreenLayout = new CardLayout();
        Screens = new HashMap<>();

        setLayout(ScreenLayout);
        setBackground(UITheme.BACKGROUND);
    }

    // REGISTER A NEW SCREEN
    public void registerScreen(
            String ScreenName, JPanel ScreenPanel) {

        if (ScreenName == null ||
                ScreenName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Screen name cannot be empty."
            );
        }

        if (ScreenPanel == null) {

            throw new IllegalArgumentException(
                    "Screen panel cannot be null."
            );
        }

        if (Screens.containsKey(ScreenName)) {

            throw new IllegalArgumentException(
                    "Screen already exists: " + ScreenName
            );
        }

        Screens.put(ScreenName, ScreenPanel);

        add(ScreenPanel, ScreenName);

        // DISPLAY FIRST REGISTERED SCREEN
        if (CurrentScreen == null) {

            showScreen(ScreenName);
        }
    }

    // DISPLAY SELECTED SCREEN
    public boolean showScreen(String ScreenName) {

        if (!Screens.containsKey(ScreenName)) {

            return false;
        }

        ScreenLayout.show(this, ScreenName);

        CurrentScreen = ScreenName;

        revalidate();
        repaint();

        return true;
    }

    // RETURN TO DASHBOARD
    public boolean showDashboard() {

        return showScreen("Dashboard");
    }

    // CHECK IF SCREEN EXISTS
    public boolean hasScreen(String ScreenName) {

        return Screens.containsKey(ScreenName);
    }

    // GET CURRENT SCREEN NAME
    public String getCurrentScreen() {

        return CurrentScreen;
    }

    // GET REGISTERED SCREEN
    public JPanel getScreen(String ScreenName) {

        return Screens.get(ScreenName);
    }

    // REPLACE EXISTING SCREEN
    public void replaceScreen(
            String ScreenName, JPanel NewScreen) {

        if (!Screens.containsKey(ScreenName)) {

            throw new IllegalArgumentException(
                    "Screen does not exist: " + ScreenName
            );
        }

        if (NewScreen == null) {

            throw new IllegalArgumentException(
                    "Replacement screen cannot be null."
            );
        }

        String PreviousScreen = CurrentScreen;

        JPanel OldScreen = Screens.get(ScreenName);

        remove(OldScreen);

        Screens.put(ScreenName, NewScreen);

        add(NewScreen, ScreenName);

        // RESTORE CURRENT SCREEN
        if (PreviousScreen != null) {

            showScreen(PreviousScreen);
        }

        revalidate();
        repaint();
    }

    // GET TOTAL REGISTERED SCREENS
    public int getScreenCount() {

        return Screens.size();
    }
}