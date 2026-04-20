package beans;

// This bean stores the username during the session
// and handles login, logout and redirection

import java.io.Serializable;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

@Named("userSessionBean")
@SessionScoped
public class UserSessionBean implements Serializable {

    // Stores the logged in username
    private String username;

    // Default constructor
    public UserSessionBean() {
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Setter for username
    public void setUsername(String username) {
        this.username = username;
    }

    // Login method: after entering a name, go to home page
    public String login() {
        return "index.xhtml?faces-redirect=true";
    }

    // Logout method: clear username and return to login page
    public String logout() {
        username = null;
        return "login.xhtml?faces-redirect=true";
    }

    // This method is called when index.xhtml loads
    // If the user is not logged in, send them to login.xhtml
    public String redirectToLogin() {
        if (username == null || username.trim().isEmpty()) {
            return "login.xhtml?faces-redirect=true";
        }
        return null;
    }
}