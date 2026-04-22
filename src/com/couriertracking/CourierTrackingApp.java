package com.couriertracking;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.couriertracking.model.Shipment;
import com.couriertracking.model.ShipmentStatus;
import com.couriertracking.model.TrackingEvent;
import com.couriertracking.service.CourierTrackingService;

public class CourierTrackingApp {
    private static final CourierTrackingService SERVICE = new CourierTrackingService();
    private static final Color APP_BACKGROUND = new Color(243, 246, 252);
    private static final Color PANEL_BACKGROUND = Color.WHITE;
    private static final Color PRIMARY = new Color(18, 76, 163);
    private static final Color PRIMARY_DARK = new Color(12, 52, 112);
    private static final Color ACCENT = new Color(11, 156, 117);
    private static final Color ACCENT_SOFT = new Color(225, 246, 239);
    private static final Color TEXT_PRIMARY = new Color(24, 34, 54);
    private static final Color TEXT_SECONDARY = new Color(99, 114, 136);
    private static final Color FIELD_BORDER = new Color(178, 190, 208);
    private static final Color CARD_BORDER = new Color(220, 227, 238);
    private static final String PAGE_WELCOME = "welcome";
    private static final String PAGE_ADD = "add";
    private static final String PAGE_TRACK = "track";
    private static final String PAGE_HUB = "hub";

    private final DefaultComboBoxModel<Shipment> shipmentModel = new DefaultComboBoxModel<>();
    private final JList<Shipment> shipmentList = new JList<>(shipmentModel);
    private final JTextField senderField = new JTextField();
    private final JTextField receiverField = new JTextField();
    private final JTextField originField = new JTextField();
    private final JTextField destinationField = new JTextField();
    private final JTextField trackingSearchField = new JTextField();
    private final JLabel trackingIdValue = createValueLabel("No shipment selected");
    private final JLabel routeValue = createValueLabel("-");
    private final JLabel locationValue = createValueLabel("-");
    private final JLabel statusValue = createStatusLabel();
    private final JTextArea historyArea = new JTextArea();
    private final JComboBox<Shipment> shipmentSelector = new JComboBox<>();
    private final JComboBox<ShipmentStatus> statusSelector = new JComboBox<>(ShipmentStatus.values());
    private final JTextField updateLocationField = new JTextField();
    private final TrackingTimelinePanel timelinePanel = new TrackingTimelinePanel();
    private final JLabel guidanceLabel = createSubHeading("Enter the tracking ID below and click Track Now.");
    private final JPanel pageContainer = new JPanel(new CardLayout());
    private final JLabel trackFeedbackLabel = createInfoLabel("Search a shipment using a tracking ID like CTS-DEL-1001.");
    private final JLabel totalShipmentsValue = createKpiValueLabel("0");
    private final JLabel inTransitValue = createKpiValueLabel("0");
    private final JLabel deliveredValue = createKpiValueLabel("0");
    private final JLabel delayedValue = createKpiValueLabel("0");

    public static void main(String[] args) {
        seedSampleData();
        configureLookAndFeel();
        SwingUtilities.invokeLater(() -> new CourierTrackingApp().show());
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception exception) {
            // Default look and feel is acceptable if the system one is unavailable.
        }
    }

    private void show() {
        JFrame frame = new JFrame("Courier Tracking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(buildRootPanel());
        frame.setSize(1240, 760);
        frame.setMinimumSize(new Dimension(1100, 700));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        refreshShipmentData();
        if (shipmentModel.getSize() > 0) {
            shipmentList.setSelectedIndex(0);
        }
    }

    private JPanel buildRootPanel() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(APP_BACKGROUND);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        root.add(buildHeaderPanel(), BorderLayout.NORTH);
        root.add(buildPageContainer(), BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_DARK, 1),
                new EmptyBorder(22, 26, 22, 26)));

        JLabel title = new JLabel("Courier Tracking System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Create courier bookings, search orders instantly, and present tracking progress in a cleaner professional interface.");
        subtitle.setForeground(new Color(222, 233, 250));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(subtitle);

        JLabel badge = new JLabel("Java Swing App", SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(new Color(255, 255, 255, 54));
        badge.setForeground(Color.WHITE);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 14));
        badge.setBorder(new EmptyBorder(12, 18, 12, 18));

        header.add(textPanel, BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);
        return header;
    }

    private JPanel buildPageContainer() {
        pageContainer.setOpaque(false);
        pageContainer.add(createScrollablePage(buildWelcomePage()), PAGE_WELCOME);
        pageContainer.add(createScrollablePage(buildAddCourierPage()), PAGE_ADD);
        pageContainer.add(createScrollablePage(buildTrackOrderPage()), PAGE_TRACK);
        pageContainer.add(createScrollablePage(buildOperationsHubPage()), PAGE_HUB);
        showPage(PAGE_WELCOME);
        return pageContainer;
    }

    private JScrollPane createScrollablePage(JPanel content) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(APP_BACKGROUND);
        return scrollPane;
    }

    private void showPage(String pageName) {
        CardLayout layout = (CardLayout) pageContainer.getLayout();
        layout.show(pageContainer, pageName);
    }

    private JPanel buildWelcomePage() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());

        JPanel hero = createCardPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));

        JLabel heroTitle = createSectionHeading("Welcome");
        heroTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        JLabel heroText = new JLabel("<html><body style='width:760px'>Manage courier bookings and order tracking with a simpler flow. Choose one task below to continue.</body></html>");
        heroText.setForeground(TEXT_SECONDARY);
        heroText.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        hero.add(heroTitle);
        hero.add(Box.createVerticalStrut(8));
        hero.add(heroText);
        hero.add(Box.createVerticalStrut(20));
        hero.add(createGuideLine("Add Courier: Register a new parcel and generate a unique tracking ID."));
        hero.add(Box.createVerticalStrut(8));
        hero.add(createGuideLine("Track Order: Search any parcel using the tracking ID and see its current progress."));
        hero.add(Box.createVerticalStrut(8));
        hero.add(createGuideLine("Operations Hub: Monitor KPIs, inspect all shipments, and push live status updates."));

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));

        JButton addCourierButton = createPrimaryButton("Add Courier");
        addCourierButton.addActionListener(event -> showPage(PAGE_ADD));

        JButton trackOrderButton = createSecondaryButton("Track Your Order");
        trackOrderButton.addActionListener(event -> showPage(PAGE_TRACK));

        JButton hubButton = createSecondaryButton("Open Operations Hub");
        hubButton.addActionListener(event -> showPage(PAGE_HUB));

        actions.add(addCourierButton);
        actions.add(Box.createHorizontalStrut(14));
        actions.add(trackOrderButton);
        actions.add(Box.createHorizontalStrut(14));
        actions.add(hubButton);

        JPanel content = createPageColumn(920);
        content.add(Box.createVerticalStrut(40));
        content.add(hero);
        content.add(Box.createVerticalStrut(24));
        actions.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(actions);
        content.add(Box.createVerticalStrut(40));
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildAddCourierPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel content = createPageColumn(860);
        content.add(Box.createVerticalStrut(18));
        content.add(buildPageBanner("Add Courier", "Create a new shipment and generate its tracking ID."));
        content.add(Box.createVerticalStrut(16));
        content.add(buildGuidePanel());
        content.add(Box.createVerticalStrut(16));
        content.add(buildCreateShipmentPanel());
        content.add(Box.createVerticalStrut(16));
        content.add(createNavigationRow());
        content.add(Box.createVerticalStrut(24));
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildTrackOrderPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel content = createPageColumn(920);
        content.add(Box.createVerticalStrut(18));
        content.add(buildPageBanner("Track Your Order", "Use the tracking ID to view shipment details and movement history."));
        content.add(Box.createVerticalStrut(16));
        content.add(buildSearchPanel());
        content.add(Box.createVerticalStrut(16));
        content.add(buildDetailPanel());
        content.add(Box.createVerticalStrut(16));
        content.add(createNavigationRow());
        content.add(Box.createVerticalStrut(24));
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildOperationsHubPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel content = createPageColumn(980);
        content.add(Box.createVerticalStrut(18));
        content.add(buildPageBanner("Operations Hub", "Live control center for shipment volume, delivery performance, and rapid status updates."));
        content.add(Box.createVerticalStrut(16));
        content.add(buildKpiRow());
        content.add(Box.createVerticalStrut(16));
        content.add(buildUpdateShipmentPanel());
        content.add(Box.createVerticalStrut(16));
        content.add(buildShipmentListPanel());
        content.add(Box.createVerticalStrut(16));
        content.add(createNavigationRow());
        content.add(Box.createVerticalStrut(24));
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildKpiRow() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 10);
        panel.add(createKpiCard("Total Shipments", totalShipmentsValue), gbc);

        gbc.gridx++;
        panel.add(createKpiCard("In Transit", inTransitValue), gbc);

        gbc.gridx++;
        panel.add(createKpiCard("Delivered", deliveredValue), gbc);

        gbc.gridx++;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(createKpiCard("Delayed", delayedValue), gbc);
        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel) {
        JPanel card = createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMinimumSize(new Dimension(180, 100));
        card.add(createSubHeading(title));
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        return card;
    }

    private JPanel buildPageBanner(String title, String subtitle) {
        JPanel panel = createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(createSectionHeading(title));
        panel.add(Box.createVerticalStrut(4));
        panel.add(createSubHeading(subtitle));
        return panel;
    }

    private JPanel createPageColumn(int maxWidth) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, Math.max(24, (1240 - maxWidth) / 2), 0, Math.max(24, (1240 - maxWidth) / 2)));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));
        return panel;
    }

    private JPanel createNavigationRow() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel navButtons = new JPanel();
        navButtons.setOpaque(false);
        navButtons.setLayout(new BoxLayout(navButtons, BoxLayout.X_AXIS));

        JButton homeButton = createSecondaryButton("Welcome");
        homeButton.addActionListener(event -> showPage(PAGE_WELCOME));
        JButton addButton = createSecondaryButton("Add Courier");
        addButton.addActionListener(event -> showPage(PAGE_ADD));
        JButton trackButton = createSecondaryButton("Track Order");
        trackButton.addActionListener(event -> showPage(PAGE_TRACK));
        JButton hubButton = createSecondaryButton("Operations Hub");
        hubButton.addActionListener(event -> showPage(PAGE_HUB));

        navButtons.add(homeButton);
        navButtons.add(Box.createHorizontalStrut(10));
        navButtons.add(addButton);
        navButtons.add(Box.createHorizontalStrut(10));
        navButtons.add(trackButton);
        navButtons.add(Box.createHorizontalStrut(10));
        navButtons.add(hubButton);
        panel.add(navButtons, BorderLayout.WEST);
        return panel;
    }

    private JPanel buildGuidePanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(createSectionHeading("Quick Guide"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(createSubHeading("Use the app in three simple steps."));
        panel.add(Box.createVerticalStrut(10));
        panel.add(createGuideLine("Step 1: Enter sender, receiver, origin, and destination in Create Shipment."));
        panel.add(Box.createVerticalStrut(6));
        panel.add(createGuideLine("Step 2: Click Create Shipment and use the generated tracking ID to search the parcel."));
        panel.add(Box.createVerticalStrut(6));
        panel.add(createGuideLine("Step 3: Choose the shipment below and update its status as it moves."));
        return panel;
    }

    private JPanel buildCreateShipmentPanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new GridBagLayout());

        JButton createButton = createPrimaryButton("Create Shipment");
        createButton.addActionListener(event -> createShipmentFromForm());

        GridBagConstraints gbc = createGbc();
        gbc.gridwidth = 2;
        panel.add(createSectionHeading("Create Shipment"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 16, 0);
        panel.add(createSubHeading("Generate a clear, route-based tracking number for each package."), gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 10);
        addField(panel, gbc, 2, "Sender Name", senderField);
        addField(panel, gbc, 4, "Receiver Name", receiverField);
        addField(panel, gbc, 6, "Origin City", originField);
        addField(panel, gbc, 8, "Destination City", destinationField);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 0, 0, 0);
        panel.add(createButton, gbc);
        return panel;
    }

    private JPanel buildUpdateShipmentPanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new GridBagLayout());

        shipmentSelector.setRenderer(new ShipmentListRenderer());
        statusSelector.setBackground(Color.WHITE);

        JButton updateButton = createSecondaryButton("Update Tracking");
        updateButton.addActionListener(event -> updateShipmentFromForm());

        GridBagConstraints gbc = createGbc();
        gbc.gridwidth = 2;
        panel.add(createSectionHeading("Update Shipment"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 16, 0);
        panel.add(createSubHeading("Move the shipment forward and refresh its current checkpoint."), gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 10);
        addField(panel, gbc, 2, "Shipment", shipmentSelector);
        addField(panel, gbc, 4, "New Status", statusSelector);
        addField(panel, gbc, 6, "Current Location", updateLocationField);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 0, 0, 0);
        panel.add(updateButton, gbc);
        return panel;
    }

    private JPanel buildShipmentListPanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(createSectionHeading("Shipment Dashboard"));
        top.add(Box.createVerticalStrut(4));
        top.add(createSubHeading("Choose any shipment to inspect the full route and product tracking details."));

        shipmentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        shipmentList.setCellRenderer(new ShipmentListRenderer());
        shipmentList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                displayShipment(shipmentList.getSelectedValue());
            }
        });

        JScrollPane scrollPane = new JScrollPane(shipmentList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 228, 238)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSearchPanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(createSectionHeading("Track Product"));
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(createSubHeading("Search using the tracking ID and open the package journey instantly."));
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(guidanceLabel);

        JButton searchButton = createPrimaryButton("Track Now");
        searchButton.addActionListener(event -> searchShipment());

        JLabel fieldLabel = createFieldLabel("Tracking ID");
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        prepareInputComponent(trackingSearchField);
        trackingSearchField.setToolTipText("Enter tracking ID like CTS-DEL-1001");
        trackingSearchField.addActionListener(event -> searchShipment());
        row.add(trackingSearchField, BorderLayout.CENTER);
        row.add(searchButton, BorderLayout.EAST);

        panel.add(textPanel);
        panel.add(Box.createVerticalStrut(14));
        panel.add(fieldLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(row);
        panel.add(Box.createVerticalStrut(10));
        panel.add(trackFeedbackLabel);
        return panel;
    }

    private JPanel buildDetailPanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new BorderLayout(0, 16));

        JPanel summary = new JPanel(new GridBagLayout());
        summary.setOpaque(false);

        GridBagConstraints gbc = createGbc();
        gbc.insets = new Insets(0, 0, 10, 16);
        addValueBlock(summary, gbc, 0, "Tracking ID", trackingIdValue);
        addValueBlock(summary, gbc, 2, "Route", routeValue);
        addValueBlock(summary, gbc, 4, "Current Location", locationValue);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 6;
        gbc.insets = new Insets(0, 24, 0, 0);
        summary.add(statusValue, gbc);

        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        historyArea.setBackground(new Color(248, 250, 253));
        historyArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setPreferredSize(new Dimension(900, 220));
        historyScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        historyScroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 226, 236)), "Shipment History"));

        JPanel lower = new JPanel();
        lower.setOpaque(false);
        lower.setLayout(new BoxLayout(lower, BoxLayout.Y_AXIS));
        lower.add(timelinePanel);
        lower.add(Box.createVerticalStrut(16));
        lower.add(historyScroll);

        panel.add(createSectionHeading("Shipment Intelligence View"), BorderLayout.NORTH);
        panel.add(summary, BorderLayout.CENTER);
        panel.add(lower, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_SECONDARY);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private void createShipmentFromForm() {
        String sender = senderField.getText().trim();
        String receiver = receiverField.getText().trim();
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();

        if (sender.isEmpty() || receiver.isEmpty() || origin.isEmpty() || destination.isEmpty()) {
            showMessage("Please fill in all shipment fields.");
            return;
        }

        Shipment shipment = SERVICE.createShipment(sender, receiver, origin, destination);
        refreshShipmentData();
        selectShipmentByTrackingId(shipment.getTrackingId());
        trackingSearchField.setText(shipment.getTrackingId());
        clearCreateForm();
        displayShipment(shipment);
        showPage(PAGE_TRACK);
        showMessage("Shipment created with tracking ID: " + shipment.getTrackingId());
    }

    private void updateShipmentFromForm() {
        Shipment shipment = (Shipment) shipmentSelector.getSelectedItem();
        ShipmentStatus status = (ShipmentStatus) statusSelector.getSelectedItem();
        String currentLocation = updateLocationField.getText().trim();

        if (shipment == null || status == null || currentLocation.isEmpty()) {
            showMessage("Please choose a shipment, status, and current location.");
            return;
        }

        SERVICE.updateShipmentStatus(shipment.getTrackingId(), status, currentLocation);
        refreshShipmentData();
        selectShipmentByTrackingId(shipment.getTrackingId());
        updateLocationField.setText("");
        showMessage("Tracking updated for " + shipment.getTrackingId());
    }

    private void searchShipment() {
        String trackingId = trackingSearchField.getText().trim().toUpperCase();
        trackingSearchField.setText(trackingId);
        if (trackingId.isEmpty()) {
            trackFeedbackLabel.setText("Please enter a tracking ID before searching.");
            trackFeedbackLabel.setForeground(new Color(176, 70, 70));
            showMessage("Enter a tracking ID first.");
            trackingSearchField.requestFocusInWindow();
            return;
        }

        Shipment shipment = SERVICE.getShipmentByTrackingId(trackingId);
        if (shipment == null) {
            trackFeedbackLabel.setText("No shipment found for " + trackingId + ". Please check the tracking ID.");
            trackFeedbackLabel.setForeground(new Color(176, 70, 70));
            showMessage("Shipment not found for tracking ID: " + trackingId);
            trackingSearchField.requestFocusInWindow();
            trackingSearchField.selectAll();
            return;
        }

        selectShipmentByTrackingId(trackingId);
        shipmentSelector.setSelectedItem(shipment);
        displayShipment(shipment);
        trackFeedbackLabel.setText("Shipment found: " + shipment.getTrackingId() + " is currently " + shipment.getCurrentStatus().getDisplayName() + ".");
        trackFeedbackLabel.setForeground(ACCENT.darker());
    }

    private void displayShipment(Shipment shipment) {
        if (shipment == null) {
            trackingIdValue.setText("No shipment selected");
            routeValue.setText("-");
            locationValue.setText("-");
            statusValue.setText("Waiting");
            historyArea.setText("");
            timelinePanel.setShipment(null);
            trackFeedbackLabel.setText("Search a shipment using a tracking ID like CTS-DEL-1001.");
            trackFeedbackLabel.setForeground(TEXT_SECONDARY);
            return;
        }

        trackingIdValue.setText(shipment.getTrackingId());
        routeValue.setText(shipment.getOrigin() + " -> " + shipment.getDestination());
        locationValue.setText(shipment.getCurrentLocation());
        statusValue.setText(shipment.getCurrentStatus().getDisplayName());
        historyArea.setText(buildHistoryText(shipment));
        timelinePanel.setShipment(shipment);
        shipmentSelector.setSelectedItem(shipment);
    }

    private String buildHistoryText(Shipment shipment) {
        StringBuilder builder = new StringBuilder();
        for (TrackingEvent event : shipment.getTrackingHistory()) {
            builder.append(event.getFormattedEventTime())
                    .append(" | ")
                    .append(event.getStatus().getDisplayName())
                    .append(" | ")
                    .append(event.getLocation())
                    .append(System.lineSeparator());
        }
        return builder.toString();
    }

    private void refreshShipmentData() {
        List<Shipment> shipments = SERVICE.getAllShipments();
        shipmentModel.removeAllElements();
        shipmentSelector.removeAllItems();
        updateKpiCards(shipments);
        for (Shipment shipment : shipments) {
            shipmentModel.addElement(shipment);
            shipmentSelector.addItem(shipment);
        }
    }

    private void updateKpiCards(List<Shipment> shipments) {
        totalShipmentsValue.setText(String.valueOf(shipments.size()));
        Map<ShipmentStatus, Integer> counts = new EnumMap<>(ShipmentStatus.class);
        for (Shipment shipment : shipments) {
            counts.put(shipment.getCurrentStatus(), counts.getOrDefault(shipment.getCurrentStatus(), 0) + 1);
        }
        inTransitValue.setText(String.valueOf(counts.getOrDefault(ShipmentStatus.IN_TRANSIT, 0)));
        deliveredValue.setText(String.valueOf(counts.getOrDefault(ShipmentStatus.DELIVERED, 0)));
        delayedValue.setText(String.valueOf(counts.getOrDefault(ShipmentStatus.DELAYED, 0)));
    }

    private void selectShipmentByTrackingId(String trackingId) {
        for (int index = 0; index < shipmentModel.getSize(); index++) {
            Shipment shipment = shipmentModel.getElementAt(index);
            if (shipment.getTrackingId().equals(trackingId)) {
                shipmentList.setSelectedIndex(index);
                shipmentList.ensureIndexIsVisible(index);
                break;
            }
        }
    }

    private void clearCreateForm() {
        senderField.setText("");
        receiverField.setText("");
        originField.setText("");
        destinationField.setText("");
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(null, message, "Courier Tracking System", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(true);
        panel.setBackground(PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER, 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, new Color(236, 241, 249))),
                new EmptyBorder(20, 20, 20, 20)));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    private JLabel createSectionHeading(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        return label;
    }

    private JLabel createSubHeading(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_SECONDARY);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

    private JLabel createGuideLine(String text) {
        JLabel label = new JLabel("<html><body style='width:330px'>" + text + "</body></html>");
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        return label;
    }

    private JLabel createStatusLabel() {
        JLabel label = new JLabel("Waiting", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(ACCENT_SOFT);
        label.setForeground(ACCENT.darker());
        label.setBorder(new EmptyBorder(14, 24, 14, 24));
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        return label;
    }

    private JLabel createKpiValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(PRIMARY_DARK);
        label.setFont(new Font("Segoe UI", Font.BOLD, 30));
        return label;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        button.setMaximumSize(new Dimension(220, 44));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = createPrimaryButton(text);
        button.setBackground(ACCENT);
        return button;
    }

    private GridBagConstraints createGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        return gbc;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(createFieldLabel(labelText), gbc);

        gbc.gridy = row + 1;
        prepareInputComponent(component);
        panel.add(component, gbc);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private void prepareInputComponent(Component component) {
        if (component instanceof JTextField) {
            JTextField field = (JTextField) component;
            field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            field.setOpaque(true);
            field.setBackground(Color.WHITE);
            field.setForeground(TEXT_PRIMARY);
            field.setCaretColor(TEXT_PRIMARY);
            field.setPreferredSize(new Dimension(280, 42));
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(FIELD_BORDER, 1),
                    new EmptyBorder(10, 12, 10, 12)));
        }
        if (component instanceof JComboBox<?>) {
            JComboBox<?> comboBox = (JComboBox<?>) component;
            comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            comboBox.setBackground(Color.WHITE);
            comboBox.setForeground(TEXT_PRIMARY);
            comboBox.setPreferredSize(new Dimension(280, 42));
            comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            comboBox.setBorder(BorderFactory.createLineBorder(FIELD_BORDER, 1));
        }
    }

    private void addValueBlock(JPanel panel, GridBagConstraints gbc, int row, String labelText, JLabel valueLabel) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(createFieldLabel(labelText), gbc);

        gbc.gridy = row + 1;
        panel.add(valueLabel, gbc);
    }

    private static void seedSampleData() {
        SERVICE.createShipment("Rahul Sharma", "Priya Verma", "Delhi", "Mumbai");
        SERVICE.updateShipmentStatus("CTS-DEL-1001", ShipmentStatus.PICKED_UP, "Delhi Sorting Hub");
        SERVICE.updateShipmentStatus("CTS-DEL-1001", ShipmentStatus.IN_TRANSIT, "Jaipur Transit Hub");
        SERVICE.createShipment("Anita Das", "Rohan Gupta", "Kolkata", "Bengaluru");
        SERVICE.updateShipmentStatus("CTS-KOL-1002", ShipmentStatus.OUT_FOR_DELIVERY, "Bengaluru Delivery Center");
    }

    private static class ShipmentListRenderer extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Shipment) {
                Shipment shipment = (Shipment) value;
                label.setText(shipment.getTrackingId() + "  |  " + shipment.getCurrentStatus().getDisplayName() + "  |  "
                        + shipment.getOrigin() + " -> " + shipment.getDestination());
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                if (!isSelected && shipment.getCurrentStatus() == ShipmentStatus.DELAYED) {
                    label.setBackground(new Color(255, 241, 241));
                    label.setForeground(new Color(146, 30, 30));
                }
            }
            return label;
        }
    }

    private static class TrackingTimelinePanel extends JPanel {
        private static final ShipmentStatus[] JOURNEY = {
                ShipmentStatus.BOOKED,
                ShipmentStatus.PICKED_UP,
                ShipmentStatus.IN_TRANSIT,
                ShipmentStatus.OUT_FOR_DELIVERY,
                ShipmentStatus.DELIVERED
        };

        private Shipment shipment;

        TrackingTimelinePanel() {
            setPreferredSize(new Dimension(560, 320));
            setBackground(new Color(248, 250, 253));
            setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 226, 236)), "Visual Tracking Path"));
        }

        void setShipment(Shipment shipment) {
            this.shipment = shipment;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int baseY = 105;
            int startX = 52;
            int gap = (width - 104) / (JOURNEY.length - 1);
            int currentIndex = getCurrentJourneyIndex();

            g2.setColor(new Color(212, 219, 229));
            g2.fillRoundRect(startX, baseY - 4, gap * (JOURNEY.length - 1), 8, 8, 8);

            if (currentIndex > 0) {
                g2.setColor(PRIMARY);
                g2.fillRoundRect(startX, baseY - 4, gap * currentIndex, 8, 8, 8);
            }

            for (int index = 0; index < JOURNEY.length; index++) {
                int x = startX + gap * index;
                boolean completed = index <= currentIndex;

                g2.setColor(completed ? PRIMARY : Color.WHITE);
                g2.fillOval(x - 18, baseY - 18, 36, 36);
                g2.setColor(completed ? PRIMARY : new Color(190, 199, 212));
                g2.drawOval(x - 18, baseY - 18, 36, 36);

                g2.setColor(completed ? Color.WHITE : TEXT_SECONDARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String stepNumber = String.valueOf(index + 1);
                int stepWidth = g2.getFontMetrics().stringWidth(stepNumber);
                g2.drawString(stepNumber, x - stepWidth / 2, baseY + 5);

                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                drawCenteredMultiline(g2, formatStageLabel(JOURNEY[index].getDisplayName()), x, baseY + 42, 14);

                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                drawCenteredMultiline(g2, formatLocationLabel(getStageLocation(index)), x, baseY + 76, 13);
            }

            if (shipment != null) {
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.drawString("Live Route: " + shipment.getOrigin() + " -> " + shipment.getDestination(), 24, 30);
                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("Current checkpoint: " + shipment.getCurrentLocation(), 24, 50);
            }

            g2.dispose();
        }

        private int getCurrentJourneyIndex() {
            if (shipment == null) {
                return -1;
            }
            if (shipment.getCurrentStatus() == ShipmentStatus.DELAYED) {
                return 2;
            }

            for (int index = 0; index < JOURNEY.length; index++) {
                if (JOURNEY[index] == shipment.getCurrentStatus()) {
                    return index;
                }
            }
            return -1;
        }

        private String getStageLocation(int index) {
            if (shipment == null) {
                return "";
            }

            ShipmentStatus targetStatus = JOURNEY[index];
            for (TrackingEvent event : shipment.getTrackingHistory()) {
                if (event.getStatus() == targetStatus) {
                    return event.getLocation();
                }
            }

            if (targetStatus == ShipmentStatus.BOOKED) {
                return shipment.getOrigin();
            }
            if (targetStatus == ShipmentStatus.DELIVERED) {
                return shipment.getDestination();
            }
            return "Pending";
        }

        private void drawCentered(Graphics2D g2, String text, int centerX, int baselineY) {
            int width = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, centerX - width / 2, baselineY);
        }

        private void drawCenteredMultiline(Graphics2D g2, String[] lines, int centerX, int startY, int lineHeight) {
            for (int index = 0; index < lines.length; index++) {
                drawCentered(g2, lines[index], centerX, startY + (index * lineHeight));
            }
        }

        private String[] formatStageLabel(String text) {
            if ("Out for Delivery".equals(text)) {
                return new String[] { "Out for", "Delivery" };
            }
            return new String[] { text };
        }

        private String[] formatLocationLabel(String text) {
            if (text == null || text.isEmpty()) {
                return new String[] { "" };
            }
            if (text.length() <= 14) {
                return new String[] { text };
            }

            int splitIndex = text.lastIndexOf(' ', Math.min(text.length() - 1, 14));
            if (splitIndex <= 0) {
                splitIndex = Math.min(14, text.length());
            }

            String first = text.substring(0, splitIndex).trim();
            String second = text.substring(splitIndex).trim();
            if (second.length() > 14) {
                second = second.substring(0, 14).trim() + "...";
            }
            return new String[] { first, second };
        }
    }
}
