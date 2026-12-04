import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StaffMember {
    private String staffId;
    private String name;
    private String role;
    private String currentStatus;
    private LocalDateTime statusTime;

    public StaffMember(String staffId, String name, String role) {
        this.staffId = staffId;
        this.name = name;
        this.role = role;
        this.currentStatus = "OFF";
        this.statusTime = LocalDateTime.now();
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public LocalDateTime getStatusTime() {
        return statusTime;
    }

    public void updateStatus(String status) {
        this.currentStatus = status;
        this.statusTime = LocalDateTime.now();
    }

    public String getLogLine() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %s (%s) -> %s at %s",
            staffId, name, role, currentStatus, statusTime.format(formatter));
    }
}
