import java.time.LocalDate;

public class LostItem extends Item {
    public LostItem(int id,String name,String description,String location){
        super(id,name,description,location);
    }

    public LostItem(int id, String name, String description, String location,
                    LocalDate reportedDate, String status) {
        super(id, name, description, location, reportedDate, status);
    }

    @Override public String getType(){return "LOST";}
}
