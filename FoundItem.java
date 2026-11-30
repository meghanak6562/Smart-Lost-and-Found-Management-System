import java.time.LocalDate;

public class FoundItem extends Item {
    public FoundItem(int id,String name,String description,String location){
        super(id,name,description,location);
    }

    public FoundItem(int id, String name, String description, String location,
                     LocalDate reportedDate, String status) {
        super(id, name, description, location, reportedDate, status);
    }

    @Override public String getType(){return "FOUND";}
}
