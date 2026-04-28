public class Operation {
    public enum Type {
        ADD,
        DELETE
    }

    private Type type;
    private Contact contact;

    public Operation(Type type, Contact contact) {
        this.type = type;
        this.contact = contact;
    }

    public Type getType() {
        return type;
    }

    public Contact getContact() {
        return contact;
    }
}