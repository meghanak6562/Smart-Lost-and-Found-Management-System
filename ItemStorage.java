import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistent local file storage for lost and found item records.
 * Uses a simple UTF-8 delimited text format with field escaping so records
 * remain human-readable while safely preserving special characters.
 */
public class ItemStorage {
    private static final String HEADER_PREFIX = "NEXT_ID|";
    private final Path storagePath;

    /**
     * Container for records loaded from disk.
     */
    public static class LoadedData {
        private final int nextId;
        private final List<LostItem> lostItems;
        private final List<FoundItem> foundItems;

        public LoadedData(int nextId, List<LostItem> lostItems, List<FoundItem> foundItems) {
            this.nextId = nextId;
            this.lostItems = lostItems;
            this.foundItems = foundItems;
        }

        public int getNextId() { return nextId; }
        public List<LostItem> getLostItems() { return lostItems; }
        public List<FoundItem> getFoundItems() { return foundItems; }
    }

    public ItemStorage(String filePath) {
        this.storagePath = Path.of(filePath);
    }

    public Path getStoragePath() {
        return storagePath;
    }

    /**
     * Saves all lost and found items along with the next ID counter to disk.
     */
    public void save(int nextId, List<LostItem> lostItems, List<FoundItem> foundItems) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_PREFIX).append(nextId).append('\n');

        appendItems(sb, lostItems);
        appendItems(sb, foundItems);

        Path parent = storagePath.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        // Write to a temporary sibling file first so an interrupted write does not corrupt saved data.
        Path tempPath = storagePath.resolveSibling(storagePath.getFileName() + ".tmp");
        Files.writeString(tempPath, sb.toString(), StandardCharsets.UTF_8);
        Files.move(tempPath, storagePath, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Loads previously saved records from disk, or returns an empty dataset if none exists yet.
     */
    public LoadedData load() throws IOException {
        List<LostItem> lostItems = new ArrayList<>();
        List<FoundItem> foundItems = new ArrayList<>();
        int nextId = 1;

        if (!Files.exists(storagePath)) {
            return new LoadedData(nextId, lostItems, foundItems);
        }

        List<String> lines = Files.readAllLines(storagePath, StandardCharsets.UTF_8);
        int maxIdSeen = 0;

        for (String line : lines) {
            if (line == null || line.isBlank()) {
                continue;
            }
            if (line.startsWith(HEADER_PREFIX)) {
                try {
                    nextId = Math.max(nextId, Integer.parseInt(line.substring(HEADER_PREFIX.length()).trim()));
                } catch (NumberFormatException ignored) {
                    // Fall back to maxIdSeen + 1 below.
                }
                continue;
            }

            List<String> parts = splitEscapedFields(line);
            if (parts.size() != 7) {
                System.err.println("Skipping malformed storage record.");
                continue;
            }

            try {
                String type = parts.get(0);
                int id = Integer.parseInt(parts.get(1));
                LocalDate date = LocalDate.parse(parts.get(2));
                String status = parts.get(3);
                String name = parts.get(4);
                String description = parts.get(5);
                String location = parts.get(6);

                if ("LOST".equalsIgnoreCase(type)) {
                    lostItems.add(new LostItem(id, name, description, location, date, status));
                } else if ("FOUND".equalsIgnoreCase(type)) {
                    foundItems.add(new FoundItem(id, name, description, location, date, status));
                }
                if (id > maxIdSeen) {
                    maxIdSeen = id;
                }
            } catch (RuntimeException ex) {
                System.err.println("Skipping unreadable storage record: " + ex.getMessage());
            }
        }

        nextId = Math.max(nextId, maxIdSeen + 1);
        return new LoadedData(nextId, lostItems, foundItems);
    }

    private void appendItems(StringBuilder sb, List<? extends Item> items) {
        for (Item item : items) {
            sb.append(item.getType()).append('|')
              .append(item.getId()).append('|')
              .append(item.getReportedDate()).append('|')
              .append(escapeField(item.getStatus())).append('|')
              .append(escapeField(item.getName())).append('|')
              .append(escapeField(item.getDescription())).append('|')
              .append(escapeField(item.getLocation())).append('\n');
        }
    }

    private String escapeField(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '|' -> out.append("\\|");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    private List<String> splitEscapedFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                switch (c) {
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    default -> current.append(c);
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '|') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
