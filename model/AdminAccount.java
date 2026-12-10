package model;

public class AdminAccount {
    private long id;
    private String username;
    private String email;
    private boolean active;
    private boolean primaryAdmin;

    public AdminAccount() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isPrimaryAdmin() { return primaryAdmin; }
    public void setPrimaryAdmin(boolean primaryAdmin) { this.primaryAdmin = primaryAdmin; }
}
