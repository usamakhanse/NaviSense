
package com.example.navisense;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


public class MainActivity extends Activity {

    private enum Screen {
        LOGIN, DASHBOARD, FLOOR, DESTINATION, MAP,
        GUIDE, BUILDING, RECENT, HELP, HISTORY
    }


    private Screen currentScreen = Screen.LOGIN;

    private String selectedFloor = "Ground Floor";
    private String selectedDestination = "Library";
    private String lastFloor = "First Floor";
    private String lastDestination = "Computer Lab";

    private String[] searchHistory = {
            "Library", "Computer Lab", "Cafeteria"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String token = getPreferences(MODE_PRIVATE).getString("auth_token", null);
        if (token != null && !token.isEmpty()) showDashboard();
        else showLogin();
    }

    // ================= LOGIN AND REGISTER =================

    private void showLogin() {

        currentScreen = Screen.LOGIN;
        setContentView(R.layout.activity_login);

        EditText email = findViewById(R.id.emailInput);
        EditText password = findViewById(R.id.passwordInput);

        TextView loginButton = findViewById(R.id.loginButton);

        // Existing login screen is retained. First valid login creates an account; later logins authenticate.
        loginButton.setOnClickListener(v -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();
            if (e.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                Toast.makeText(this, "Enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }
            if (p.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            loginButton.setEnabled(false);
            ApiClient.loginOrRegister(e, p, new ApiClient.Callback() {
                @Override public void onSuccess(org.json.JSONObject result) {
                    loginButton.setEnabled(true);
                    String token = result.optString("token", "");
                    getPreferences(MODE_PRIVATE).edit().putString("auth_token", token).apply();
                    Toast.makeText(MainActivity.this, result.optString("message", "Login successful"), Toast.LENGTH_SHORT).show();
                    showDashboard();
                }
                @Override public void onError(String message) {
                    loginButton.setEnabled(true);
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    // ================= DASHBOARD =================

    private void showDashboard() {

        currentScreen = Screen.DASHBOARD;
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.startNavigationButton)
                .setOnClickListener(v -> showFloor());

        findViewById(R.id.selectFloorButton)
                .setOnClickListener(v -> showFloor());

        findViewById(R.id.buildingInfoButton)
                .setOnClickListener(v -> showBuildingInfo());

        findViewById(R.id.recentRouteButton)
                .setOnClickListener(v -> showRecentRoute());

        findViewById(R.id.quickSearchButton)
                .setOnClickListener(v -> showSearchHistory());

        // LOGOUT
        findViewById(R.id.logoutButton).setOnClickListener(v -> {

            getPreferences(MODE_PRIVATE).edit().remove("auth_token").apply();

            Toast.makeText(this,
                    "Logged Out Successfully",
                    Toast.LENGTH_SHORT).show();

            showLogin();
        });

        View backHeader = findViewById(R.id.btnHeaderBack);

        if (backHeader != null) {
            backHeader.setOnClickListener(v -> showHelp());
        }
    }

    // ================= FLOOR =================

    private void showFloor() {

        currentScreen = Screen.FLOOR;
        setContentView(R.layout.activity_floor);

        findViewById(R.id.groundFloorButton)
                .setOnClickListener(v -> chooseFloor("Ground Floor"));

        findViewById(R.id.firstFloorButton)
                .setOnClickListener(v -> chooseFloor("First Floor"));

        findViewById(R.id.secondFloorButton)
                .setOnClickListener(v -> chooseFloor("Second Floor"));

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showDashboard());
    }

    private void chooseFloor(String floor) {

        selectedFloor = floor;
        showDestination();
    }

    // ================= DESTINATION =================

    private void showDestination() {

        currentScreen = Screen.DESTINATION;
        setContentView(R.layout.activity_destination);

        findViewById(R.id.libraryButton)
                .setOnClickListener(v -> chooseDestination("Library"));

        findViewById(R.id.computerLabButton)
                .setOnClickListener(v -> chooseDestination("Computer Lab"));

        findViewById(R.id.officeButton)
                .setOnClickListener(v -> chooseDestination("Office"));

        findViewById(R.id.cafeteriaButton)
                .setOnClickListener(v -> chooseDestination("Cafeteria"));

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showFloor());
    }

    private void chooseDestination(String destination) {

        selectedDestination = destination;

        lastFloor = selectedFloor;
        lastDestination = selectedDestination;

        addSearch(destination);
        String token = getPreferences(MODE_PRIVATE).getString("auth_token", "");
        if (!token.isEmpty()) {
            ApiClient.saveRoute(token, selectedFloor, selectedDestination, new ApiClient.Callback() {
                @Override public void onSuccess(org.json.JSONObject result) { }
                @Override public void onError(String message) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        }
        showMap();
    }

    // ================= MAP =================

    private void showMap() {

        currentScreen = Screen.MAP;
        setContentView(R.layout.activity_map);

        TextView info = findViewById(R.id.mapInfoText);

        if (info != null) {
            info.setText(
                    "Floor: " + selectedFloor +
                            "\nDestination: " + selectedDestination
            );
        }

        findViewById(R.id.mapStartButton)
                .setOnClickListener(v -> showGuide());

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showDestination());
    }

    // ================= GUIDE =================

    private void showGuide() {

        currentScreen = Screen.GUIDE;
        setContentView(R.layout.activity_guide);

        findViewById(R.id.finishGuideButton)
                .setOnClickListener(v -> showDashboard());

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showMap());
    }

    // ================= BUILDING INFO =================

    private void showBuildingInfo() {

        currentScreen = Screen.BUILDING;
        setContentView(R.layout.activity_building);

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showDashboard());
    }

    // ================= RECENT ROUTE =================

    private void showRecentRoute() {

        currentScreen = Screen.RECENT;
        setContentView(R.layout.activity_recent);

        TextView route = findViewById(R.id.recentRouteText);

        if (route != null) {
            route.setText(
                    "Floor: " + lastFloor +
                            "\nDestination: " + lastDestination
            );
        }

        findViewById(R.id.openRouteButton).setOnClickListener(v -> {

            selectedFloor = lastFloor;
            selectedDestination = lastDestination;

            showMap();
        });

        findViewById(R.id.clearRouteButton).setOnClickListener(v -> {

            lastFloor = "Not available";
            lastDestination = "No recent destination";

            if (route != null) {
                route.setText("No recent route");
            }

            Toast.makeText(this,
                    "Route history cleared",
                    Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showDashboard());
    }

    // ================= HELP =================

    private void showHelp() {

        currentScreen = Screen.HELP;
        setContentView(R.layout.activity_help);

        findViewById(R.id.receptionButton)
                .setOnClickListener(v ->
                        showInfo("Reception",
                                "Please visit the reception desk."));

        findViewById(R.id.emergencyExitButton)
                .setOnClickListener(v ->
                        showInfo("Emergency Exit",
                                "Follow the emergency exit signs."));

        findViewById(R.id.securityButton)
                .setOnClickListener(v ->
                        showInfo("Security Desk",
                                "Please contact the security desk."));

        findViewById(R.id.contactHelpButton)
                .setOnClickListener(v ->
                        showInfo("Contact Help",
                                "Please contact mall staff for assistance."));

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showDashboard());
    }

    // ================= SEARCH HISTORY =================

    private void showSearchHistory() {

        currentScreen = Screen.HISTORY;
        setContentView(R.layout.activity_history);

        findViewById(R.id.historyLibrary)
                .setOnClickListener(v ->
                        openHistoryDestination("Library"));

        findViewById(R.id.historyComputerLab)
                .setOnClickListener(v ->
                        openHistoryDestination("Computer Lab"));

        findViewById(R.id.historyCafeteria)
                .setOnClickListener(v ->
                        openHistoryDestination("Cafeteria"));

        findViewById(R.id.openAgainButton).setOnClickListener(v -> {

            String destination = searchHistory.length > 0
                    ? searchHistory[0]
                    : "Library";

            openHistoryDestination(destination);
        });

        findViewById(R.id.clearSearchButton).setOnClickListener(v -> {

            searchHistory = new String[0];

            Toast.makeText(this,
                    "Search history cleared",
                    Toast.LENGTH_SHORT).show();

            showSearchHistory();
        });

        findViewById(R.id.btnHeaderBack)
                .setOnClickListener(v -> showDashboard());
    }

    private void openHistoryDestination(String destination) {

        selectedDestination = destination;
        selectedFloor = "Ground Floor";

        lastDestination = destination;
        lastFloor = selectedFloor;

        addSearch(destination);

        showMap();
    }

    private void addSearch(String destination) {

        String[] updated = new String[
                Math.min(searchHistory.length + 1, 3)
                ];

        updated[0] = destination;

        for (int i = 1; i < updated.length; i++) {
            updated[i] = searchHistory[i - 1];
        }

        searchHistory = updated;
    }

    // ================= ALERT DIALOG =================

    private void showInfo(String title, String message) {

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK",
                        (dialog, which) -> dialog.dismiss())
                .show();
    }

    // ================= BACK BUTTON =================

    @Override
    public void onBackPressed() {

        switch (currentScreen) {

            case LOGIN:
            case DASHBOARD:
                super.onBackPressed();
                break;

            case FLOOR:
            case BUILDING:
            case RECENT:
            case HELP:
            case HISTORY:
                showDashboard();
                break;

            case DESTINATION:
                showFloor();
                break;

            case MAP:
                showDestination();
                break;

            case GUIDE:
                showMap();
                break;

            default:
                super.onBackPressed();
                break;
        }
    }
}
