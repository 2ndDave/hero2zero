package de.iu.hero2zero.bean;

import de.iu.hero2zero.entity.Co2DataRecord;
import de.iu.hero2zero.entity.User;
import de.iu.hero2zero.service.Co2DataService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

@Named("scientistDashboardBean")
@ViewScoped
public class ScientistDashboardBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private Co2DataRecord newRecord;
    private User loggedInUser;

    @Inject
    private Co2DataService co2Service;

    @PostConstruct
    public void init() {
        this.newRecord = new Co2DataRecord();
        // Beispielhafter User-Kontext für den Prototyp
        this.loggedInUser = new User("Dr. Schmidt", "hash123", "SCIENTIST");
    }

    public String createNewRecord() {
        try {
            newRecord.setCreatedBy(loggedInUser);
            co2Service.saveRecord(newRecord);
            
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Erfolg", "CO2-Datensatz erfolgreich hinterlegt."));
            
            this.newRecord = new Co2DataRecord(); // Formular zurücksetzen
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Fehler: " + rootCause.getMessage(), rootCause.getMessage()));
            return null;
        }
    }

    // --- WICHTIG: Getter und Setter für JSF ---
    public Co2DataRecord getNewRecord() { 
        return newRecord; 
    }
    
    public void setNewRecord(Co2DataRecord newRecord) { 
        this.newRecord = newRecord; 
    }

    public User getLoggedInUser() { 
        return loggedInUser; 
    }
    
    public void setLoggedInUser(User loggedInUser) { 
        this.loggedInUser = loggedInUser; 
    }
}