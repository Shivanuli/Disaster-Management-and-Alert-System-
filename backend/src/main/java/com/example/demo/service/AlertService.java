package com.example.demo.service;

import com.example.demo.Entity.Alert;
import com.example.demo.Entity.DisasterEvent;
import com.example.demo.Entity.User;
import com.example.demo.Entity.UserProfile;
import com.example.demo.repository.AlertRepository;
import com.example.demo.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final UserService userService;
    private final UserProfileRepository userProfileRepository;

    public AlertService(AlertRepository alertRepository, UserService userService,
            UserProfileRepository userProfileRepository) {
        this.alertRepository = alertRepository;
        this.userService = userService;
        this.userProfileRepository = userProfileRepository;
    }

    /**
     * Create a region-based alert from a verified disaster event.
     * This alert will only be visible to users in the same country+state.
     */
    public Alert createAlertFromDisaster(DisasterEvent disaster, String createdBy) {
        System.out.println("[AlertService] Creating alert for disaster " + disaster.getId() + " by " + createdBy);
        Alert alert = new Alert();
        alert.setDisasterId(disaster.getId());

        String msg = (disaster.getTitle() != null ? disaster.getTitle() : "") + " - "
                + (disaster.getDescription() != null ? disaster.getDescription() : "");
        if (msg.length() > 60000)
            msg = msg.substring(0, 59990) + "...";
        alert.setMessage(msg);

        // Defensive checks for enums
        String sev = disaster.getSeverity() != null ? disaster.getSeverity().name() : "MEDIUM";
        String type = disaster.getDisasterType() != null ? disaster.getDisasterType().name() : "OTHER";

        alert.setSeverity(sev);
        alert.setDisasterType(type);
        alert.setCountry(disaster.getCountry());
        alert.setState(disaster.getState());
        alert.setCity(disaster.getCity());

        // Truncate region if too long
        String loc = disaster.getLocationName();
        if (loc != null && loc.length() > 500)
            loc = loc.substring(0, 497) + "...";
        alert.setRegion(loc != null ? loc : "Unknown Location");

        alert.setCreatedBy(createdBy);
        System.out.println("[AlertService] Saving alert: "
                + alert.getMessage().substring(0, Math.min(50, alert.getMessage().length())) + "...");
        try {
            return alertRepository.save(alert);
        } catch (Exception e) {
            System.err.println("[AlertService] ERROR saving alert: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Legacy: create alert with just region string
     */
    public Alert createAlert(String region, String message, String severity, String createdBy) {
        Alert alert = new Alert(region, message, severity, createdBy);
        return alertRepository.save(alert);
    }

    /**
     * Get alerts for a user's region (country+state match)
     */
    public List<Alert> getAlertsForUser(String email) {
        User user = userService.findByEmail(email).orElse(null);
        if (user == null)
            return getAllAlerts();

        return userProfileRepository.findByUser(user)
                .map(profile -> {
                    String country = profile.getCountry();
                    String state = profile.getState();
                    if (country != null && !country.isEmpty() && state != null && !state.isEmpty()) {
                        return alertRepository.findByCountryAndStateOrderByCreatedAtDesc(country, state);
                    }
                    // Fallback to old region-based lookup
                    String region = profile.getRegion();
                    if (region != null && !region.isEmpty()) {
                        return alertRepository.findByRegion(region);
                    }
                    return getAllAlerts();
                })
                .orElse(getAllAlerts());
    }

    public List<Alert> getAlertsByRegion(String region) {
        return alertRepository.findByRegion(region);
    }

    public List<Alert> getAlertsByCountryAndState(String country, String state) {
        return alertRepository.findByCountryAndStateOrderByCreatedAtDesc(country, state);
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }
}
