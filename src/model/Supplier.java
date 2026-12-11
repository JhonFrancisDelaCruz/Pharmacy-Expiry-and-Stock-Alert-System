package model;

/** A company that delivers stock. */
public class Supplier {

    private int id;
    private String name;
    private String contactPerson;
    private String phone;
    private String address;

    public Supplier(int id, String name, String contactPerson, String phone, String address) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.address = address;
    }

    public String getCode() {
        return String.format("S%03d", id);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContactPerson() { return contactPerson; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return name;
    }
}
