package de.nordakademie.iaa.library.masterdata;

import jakarta.persistence.*;

@Entity
@Table(name = "borrowers")
public class Borrower {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 120)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 120)
    private String lastName;

    @Column(name = "matriculation_number", nullable = false, unique = true, length = 32)
    private String matriculationNumber;

    protected Borrower() {
        // JPA
    }

    public Borrower(String firstName, String lastName, String matriculationNumber) {
        this.firstName = normalize(firstName);
        this.lastName = normalize(lastName);
        this.matriculationNumber = normalize(matriculationNumber);
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getMatriculationNumber() {
        return matriculationNumber;
    }

    // Aktualisiert alle Stammdaten des Ausleihers.
    public void update(String firstName, String lastName, String matriculationNumber) {
        this.firstName = normalize(firstName);
        this.lastName = normalize(lastName);
        this.matriculationNumber = normalize(matriculationNumber);
    }

    // Liefert eine Anzeigevariante bestehend aus Vor- und Nachnamen.
    public String label() {
        return firstName + " " + lastName;
    }

    // Schneidet Eingaben zurecht und ersetzt null durch einen leeren String.
    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
