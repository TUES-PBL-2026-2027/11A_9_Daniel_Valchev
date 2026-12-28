
package yenpot.model;

public class Member {

    private long id;
    private String name;
    private String email;

    // Constructor for a new member
    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // Constructor for a member loaded from the db
    public Member(long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
