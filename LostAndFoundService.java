import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core service managing lost and found item records, matching, claiming, and persistence.
 * Supports both the original console interface and the Swing desktop application.
 */
public class LostAndFoundService {
    private static final String DEFAULT_STORAGE_FILE = "lost_and_found_data.txt";

    private final List<LostItem> lostItems = new ArrayList<>();
    private final List<FoundItem> foundItems = new ArrayList<>();
    private final ItemStorage storage;
    private int nextId = 1;

    /**
     * Represents a potential match between an open lost item and an open found item.
     */
    public static class MatchPair {
        private final LostItem lostItem;
        private final FoundItem foundItem;

        public MatchPair(LostItem lostItem, FoundItem foundItem) {
            this.lostItem = lostItem;
            this.foundItem = foundItem;
        }

        public LostItem getLostItem() { return lostItem; }
        public FoundItem getFoundItem() { return foundItem; }
    }

    public LostAndFoundService() {
        this(new ItemStorage(DEFAULT_STORAGE_FILE));
    }

    public LostAndFoundService(ItemStorage storage) {
        this.storage = storage;
        loadRecords();
    }

    public void reportLostItem(String n, String d, String l) {
        LostItem item = addLostItem(n, d, l);
        System.out.println("Lost item reported. Your item ID is " + item.getId() + ".");
    }

    public void reportFoundItem(String n, String d, String l) {
        FoundItem item = addFoundItem(n, d, l);
        System.out.println("Found item reported. Its item ID is " + item.getId() + ".");
    }

    /**
     * Creates, stores, and persists a new lost item report.
     */
    public LostItem addLostItem(String name, String description, String location) {
        String cleanName = requireNonBlank(name, "Item name");
        String cleanDesc = requireNonBlank(description, "Description");
        String cleanLoc = requireNonBlank(location, "Lost location");

        LostItem item = new LostItem(nextId++, cleanName, cleanDesc, cleanLoc);
        lostItems.add(item);
        saveRecords();
        return item;
    }

    /**
     * Creates, stores, and persists a new found item report.
     */
    public FoundItem addFoundItem(String name, String description, String location) {
        String cleanName = requireNonBlank(name, "Item name");
        String cleanDesc = requireNonBlank(description, "Description");
        String cleanLoc = requireNonBlank(location, "Found location");

        FoundItem item = new FoundItem(nextId++, cleanName, cleanDesc, cleanLoc);
        foundItems.add(item);
        saveRecords();
        return item;
    }

    public List<LostItem> getLostItems() {
        return Collections.unmodifiableList(lostItems);
    }

    public List<FoundItem> getFoundItems() {
        return Collections.unmodifiableList(foundItems);
    }

    public List<FoundItem> getOpenFoundItems() {
        List<FoundItem> open = new ArrayList<>();
        for (FoundItem item : foundItems) {
            if ("OPEN".equals(item.getStatus())) {
                open.add(item);
            }
        }
        return open;
    }

    public List<Item> getAllItems() {
        List<Item> all = new ArrayList<>(lostItems.size() + foundItems.size());
        all.addAll(lostItems);
        all.addAll(foundItems);
        return all;
    }

    public void displayLostItems() { display(lostItems, "No lost items reported."); }
    public void displayFoundItems() { display(foundItems, "No found items reported."); }

    private void display(List<? extends Item> items, String empty) {
        if (items.isEmpty()) { System.out.println(empty); return; }
        for (Item item : items) item.displayDetails();
    }

    public void searchItems(String key) {
        List<Item> matches = searchMatchingItems(key);
        if (matches.isEmpty()) {
            System.out.println("No matching items found.");
            return;
        }
        for (Item item : matches) {
            item.displayDetails();
        }
    }

    /**
     * Returns all lost and found items matching the given keyword in name, description, or location.
     */
    public List<Item> searchMatchingItems(String key) {
        List<Item> results = new ArrayList<>();
        if (key == null || key.trim().isEmpty()) {
            return results;
        }
        String trimmed = key.trim();
        for (LostItem item : lostItems) {
            if (item.matches(trimmed)) results.add(item);
        }
        for (FoundItem item : foundItems) {
            if (item.matches(trimmed)) results.add(item);
        }
        return results;
    }

    public void findPossibleMatches() {
        List<MatchPair> matches = getPossibleMatches();
        if (matches.isEmpty()) {
            System.out.println("No possible matches found.");
            return;
        }
        for (MatchPair pair : matches) {
            System.out.println("\nPossible match (verify ownership manually):");
            pair.getLostItem().displayDetails();
            pair.getFoundItem().displayDetails();
        }
    }

    /**
     * Finds pairs of OPEN lost and found items whose names match case-insensitively.
     */
    public List<MatchPair> getPossibleMatches() {
        List<MatchPair> matches = new ArrayList<>();
        for (LostItem lost : lostItems) {
            for (FoundItem found : foundItems) {
                if ("OPEN".equals(lost.getStatus()) && "OPEN".equals(found.getStatus())
                        && lost.getName().equalsIgnoreCase(found.getName())) {
                    matches.add(new MatchPair(lost, found));
                }
            }
        }
        return matches;
    }

    public void claimFoundItem(int id) {
        if (markFoundItemClaimed(id)) {
            System.out.println("Item " + id + " marked as CLAIMED.");
        } else {
            System.out.println("No open found item exists with ID " + id + ".");
        }
    }

    /**
     * Marks an OPEN found item as CLAIMED and persists the updated state.
     * Returns true if an open found item with the given ID was found and claimed.
     */
    public boolean markFoundItemClaimed(int id) {
        for (FoundItem item : foundItems) {
            if (item.getId() == id && "OPEN".equals(item.getStatus())) {
                item.setStatus("CLAIMED");
                saveRecords();
                return true;
            }
        }
        return false;
    }

    public int getTotalLostCount() {
        return lostItems.size();
    }

    public int getTotalFoundCount() {
        return foundItems.size();
    }

    public int getClaimedItemsCount() {
        int count = 0;
        for (FoundItem item : foundItems) {
            if ("CLAIMED".equalsIgnoreCase(item.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getOpenLostCount() {
        int count = 0;
        for (LostItem item : lostItems) {
            if ("OPEN".equalsIgnoreCase(item.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getOpenFoundCount() {
        int count = 0;
        for (FoundItem item : foundItems) {
            if ("OPEN".equalsIgnoreCase(item.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public String getStorageLocation() {
        return storage.getStoragePath().toAbsolutePath().toString();
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private void loadRecords() {
        try {
            ItemStorage.LoadedData data = storage.load();
            lostItems.clear();
            foundItems.clear();
            lostItems.addAll(data.getLostItems());
            foundItems.addAll(data.getFoundItems());
            nextId = data.getNextId();
        } catch (IOException ex) {
            System.err.println("Could not load saved records: " + ex.getMessage());
        }
    }

    private void saveRecords() {
        try {
            storage.save(nextId, lostItems, foundItems);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save records to local storage: " + ex.getMessage(), ex);
        }
    }
}
