import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Reusable form panel for reporting either a Lost Item or a Found Item.
 * Validates inputs and delegates persistence to LostAndFoundService.
 */
public class ReportItemPanel extends JPanel {
    public enum Mode { LOST, FOUND }

    private final Mode mode;
    private final LostAndFoundService service;
    private final Runnable onDataChanged;

    private JTextField nameField;
    private JTextArea descriptionArea;
    private JTextField locationField;

    public ReportItemPanel(Mode mode, LostAndFoundService service, Runnable onDataChanged) {
        this.mode = mode;
        this.service = service;
        this.onDataChanged = onDataChanged;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        boolean isLost = (mode == Mode.LOST);
        add(UITheme.createPageHeader(
                isLost ? "Report Lost Item" : "Report Found Item",
                isLost
                        ? "Submit details about an item you lost so it can be matched with found reports."
                        : "Log an item you found so its rightful owner can locate and claim it.",
                null
        ), BorderLayout.NORTH);

        // Center the form card cleanly on wide screens
        JPanel centeringWrapper = new JPanel(new GridBagLayout());
        centeringWrapper.setOpaque(false);

        UITheme.RoundedPanel formCard = new UITheme.RoundedPanel();
        formCard.setTopAccentColor(isLost ? UITheme.LOST_ACCENT : UITheme.FOUND_ACCENT);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        formCard.setPreferredSize(new Dimension(620, 430));

        JLabel cardHeading = new JLabel(isLost ? "Lost Item Information" : "Found Item Information");
        cardHeading.setFont(UITheme.FONT_SECTION_TITLE);
        cardHeading.setForeground(UITheme.NAVY_DARK);
        cardHeading.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(cardHeading);
        formCard.add(Box.createVerticalStrut(18));

        // Item Name
        formCard.add(createFieldLabel("Item Name *"));
        formCard.add(Box.createVerticalStrut(6));
        nameField = UITheme.createTextField();
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(nameField);
        formCard.add(Box.createVerticalStrut(14));

        // Description
        formCard.add(createFieldLabel("Description * (color, brand, distinguishing marks)"));
        formCard.add(Box.createVerticalStrut(6));
        descriptionArea = UITheme.createTextArea(4);
        JScrollPane descScroll = UITheme.wrapTextArea(descriptionArea);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        descScroll.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(descScroll);
        formCard.add(Box.createVerticalStrut(14));

        // Location
        formCard.add(createFieldLabel(isLost ? "Lost Location *" : "Found Location *"));
        formCard.add(Box.createVerticalStrut(6));
        locationField = UITheme.createTextField();
        locationField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        locationField.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(locationField);
        formCard.add(Box.createVerticalStrut(22));

        // Buttons Row
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        UITheme.RoundedButton clearBtn = new UITheme.RoundedButton("Clear Form", UITheme.RoundedButton.Style.SECONDARY);
        clearBtn.addActionListener(e -> clearForm());

        UITheme.RoundedButton submitBtn = new UITheme.RoundedButton(
                isLost ? "Submit Lost Report" : "Submit Found Report",
                UITheme.RoundedButton.Style.PRIMARY
        );
        submitBtn.addActionListener(e -> handleSubmit());

        actions.add(clearBtn);
        actions.add(submitBtn);
        formCard.add(actions);

        centeringWrapper.add(formCard);
        add(centeringWrapper, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_LABEL);
        label.setForeground(UITheme.TEXT_PRIMARY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void handleSubmit() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();

        if (name.isEmpty()) {
            showValidationError("Please enter the item name.", nameField);
            return;
        }
        if (description.isEmpty()) {
            showValidationError("Please enter a description for the item.", descriptionArea);
            return;
        }
        if (location.isEmpty()) {
            showValidationError(
                    mode == Mode.LOST ? "Please enter where the item was lost." : "Please enter where the item was found.",
                    locationField
            );
            return;
        }

        try {
            Item created = (mode == Mode.LOST)
                    ? service.addLostItem(name, description, location)
                    : service.addFoundItem(name, description, location);

            clearForm();
            onDataChanged.run();

            JOptionPane.showMessageDialog(
                    this,
                    (mode == Mode.LOST ? "Lost" : "Found")
                            + " item reported successfully!\nAssigned Item ID: #" + created.getId(),
                    "Report Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save item report: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showValidationError(String message, java.awt.Component focusTarget) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
        focusTarget.requestFocusInWindow();
    }

    public void clearForm() {
        nameField.setText("");
        descriptionArea.setText("");
        locationField.setText("");
        nameField.requestFocusInWindow();
    }
}
