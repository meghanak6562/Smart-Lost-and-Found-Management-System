import java.time.LocalDate;

public abstract class Item {
    private final int id;
    private final String name, description, location;
    private final LocalDate reportedDate;
    private String status;

    public Item(int id, String name, String description, String location) {
        this(id, name, description, location, LocalDate.now(), "OPEN");
    }

    /**
     * Overloaded constructor used when restoring saved records from local storage.
     */
    protected Item(int id, String name, String description, String location,
                   LocalDate reportedDate, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.reportedDate = (reportedDate != null) ? reportedDate : LocalDate.now();
        this.status = (status != null && !status.isBlank()) ? status : "OPEN";
    }

    public int getId(){return id;}
    public String getName(){return name;}
    public String getDescription(){return description;}
    public String getLocation(){return location;}
    public LocalDate getReportedDate(){return reportedDate;}
    public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}
    public boolean matches(String key){
        key=key.toLowerCase();
        return name.toLowerCase().contains(key) ||
               description.toLowerCase().contains(key) ||
               location.toLowerCase().contains(key);
    }
    public abstract String getType();
    public void displayDetails(){
        System.out.println("----------------------------------------");
        System.out.println("Type        : "+getType());
        System.out.println("ID          : "+id);
        System.out.println("Name        : "+name);
        System.out.println("Description : "+description);
        System.out.println("Location    : "+location);
        System.out.println("Reported    : "+reportedDate);
        System.out.println("Status      : "+status);
    }
}
