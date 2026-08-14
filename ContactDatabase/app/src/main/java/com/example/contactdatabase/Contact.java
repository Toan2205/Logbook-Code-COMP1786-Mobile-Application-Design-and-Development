package com.example.contactdatabase;

public class Contact {
    private int id;
    private String name;
    private String dateOfBirth;
    private String email;
    private String avatarName;

    public Contact() { }

    public Contact(String name, String dateOfBirth, String email, String avatarName) {
        this(0, name, dateOfBirth, email, avatarName);
    }

    public Contact(int id, String name, String dateOfBirth, String email, String avatarName) {
        this.id = id;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.avatarName = avatarName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvatarName() { return avatarName; }
    public void setAvatarName(String avatarName) { this.avatarName = avatarName; }
}
