package hostel.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HostelAllocationSystem extends JFrame {

    private final HostelAllocationService allocationService;

    private JTextField studentIdField;
    private JTextField studentNameField;
    private JComboBox<Gender> genderCombo;
    private JComboBox<ProgramLevel> programLevelCombo;
    private JCheckBox scholarshipCheck;
    private JCheckBox medicalNeedCheck;
    private JCheckBox physicallyDisabledCheck;
    private JComboBox<RoomType> preferredRoomTypeCombo;

    private JLabel totalRoomsLabel;
    private JLabel availableRoomsLabel;
    private JLabel allocatedRoomsLabel;

    private DefaultTableModel roomTableModel;
    private DefaultTableModel allocationTableModel;

    public HostelAllocationSystem() {
        super("Hostel Allocation System");
        this.allocationService = new HostelAllocationService();
        initializeDemoData();
        initializeUi();
        refreshUi();
    }

    private void initializeDemoData() {
        allocationService.addRoom(new Room("B101", RoomType.SINGLE, Gender.MALE, true));
        allocationService.addRoom(new Room("B102", RoomType.SINGLE, Gender.FEMALE, true));
        allocationService.addRoom(new Room("B201", RoomType.DOUBLE, Gender.MALE, false));
        allocationService.addRoom(new Room("B202", RoomType.DOUBLE, Gender.FEMALE, false));
        allocationService.addRoom(new Room("B301", RoomType.TRIPLE, Gender.MALE, false));
        allocationService.addRoom(new Room("B302", RoomType.TRIPLE, Gender.FEMALE, false));
    }

    private void initializeUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(12, 12));
        rootPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        rootPanel.add(createFormPanel(), BorderLayout.WEST);
        rootPanel.add(createDashboardPanel(), BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(360, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        form.add(new JLabel("Student ID"), gbc);
        gbc.gridx = 1;
        studentIdField = new JTextField();
        form.add(studentIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        form.add(new JLabel("Name"), gbc);
        gbc.gridx = 1;
        studentNameField = new JTextField();
        form.add(studentNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        form.add(new JLabel("Gender"), gbc);
        gbc.gridx = 1;
        genderCombo = new JComboBox<>(Gender.values());
        form.add(genderCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        form.add(new JLabel("Program Level"), gbc);
        gbc.gridx = 1;
        programLevelCombo = new JComboBox<>(ProgramLevel.values());
        form.add(programLevelCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        form.add(new JLabel("Preferred Room Type"), gbc);
        gbc.gridx = 1;
        preferredRoomTypeCombo = new JComboBox<>(RoomType.values());
        form.add(preferredRoomTypeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        scholarshipCheck = new JCheckBox("Scholarship Student");
        form.add(scholarshipCheck, gbc);

        gbc.gridy++;
        medicalNeedCheck = new JCheckBox("Medical Need (Special Room Priority)");
        form.add(medicalNeedCheck, gbc);

        gbc.gridy++;
        physicallyDisabledCheck = new JCheckBox("Physical Disability (Accessible Room Required)");
        form.add(physicallyDisabledCheck, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        JButton allocateBtn = new JButton("Allocate Room");
        JButton clearBtn = new JButton("Clear Form");
        JButton releaseBtn = new JButton("Release Selected Allocation");

        allocateBtn.addActionListener(e -> allocateRoomAction());
        clearBtn.addActionListener(e -> clearForm());
        releaseBtn.addActionListener(e -> releaseSelectedAllocation());

        buttonPanel.add(allocateBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(releaseBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        totalRoomsLabel = createSummaryLabel("Total Rooms: 0");
        availableRoomsLabel = createSummaryLabel("Available: 0");
        allocatedRoomsLabel = createSummaryLabel("Allocated: 0");

        summaryPanel.add(totalRoomsLabel);
        summaryPanel.add(availableRoomsLabel);
        summaryPanel.add(allocatedRoomsLabel);

        JTabbedPane tabs = new JTabbedPane();

        roomTableModel = new DefaultTableModel(
                new Object[]{"Room No", "Type", "Gender", "Accessible", "Occupied", "Occupant"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable roomTable = new JTable(roomTableModel);
        tabs.add("Rooms", new JScrollPane(roomTable));

        allocationTableModel = new DefaultTableModel(
                new Object[]{"Student ID", "Name", "Gender", "Program", "Room", "Type", "Eligibility"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable allocationTable = new JTable(allocationTableModel);
        allocationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabs.add("Allocations", new JScrollPane(allocationTable));

        panel.add(summaryPanel, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createSummaryLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(230, 236, 245));
        label.setBorder(new EmptyBorder(10, 10, 10, 10));
        return label;
    }

    private void allocateRoomAction() {
        String studentId = studentIdField.getText().trim();
        String name = studentNameField.getText().trim();

        if (studentId.isEmpty() || name.isEmpty()) {
            showError("Student ID and Name are required.");
            return;
        }

        if (allocationService.hasAllocation(studentId)) {
            showError("Student already has an allocated room.");
            return;
        }

        Student student = new Student(
                studentId,
                name,
                (Gender) genderCombo.getSelectedItem(),
                (ProgramLevel) programLevelCombo.getSelectedItem(),
                scholarshipCheck.isSelected(),
                medicalNeedCheck.isSelected(),
                physicallyDisabledCheck.isSelected(),
                (RoomType) preferredRoomTypeCombo.getSelectedItem()
        );

        AllocationResult result = allocationService.allocateRoom(student);

        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this,
                    "Room allocated successfully!\nRoom: " + result.getRoom().roomNumber,
                    "Allocation Success",
                    JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshUi();
        } else {
            showError(result.getMessage());
        }
    }

    private void releaseSelectedAllocation() {
        int row = allocationTableModel.getRowCount() == 0 ? -1 : -1;
        JTable table = findAllocationTable();
        if (table != null) {
            row = table.getSelectedRow();
        }

        if (row < 0) {
            showError("Please select an allocation from the Allocations tab.");
            return;
        }

        String studentId = String.valueOf(allocationTableModel.getValueAt(row, 0));
        boolean released = allocationService.releaseRoom(studentId);

        if (released) {
            JOptionPane.showMessageDialog(this, "Allocation released.", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshUi();
        } else {
            showError("Could not release allocation.");
        }
    }

    private JTable findAllocationTable() {
        Container root = getContentPane();
        return findTableByModel(root, allocationTableModel);
    }

    private JTable findTableByModel(Container container, DefaultTableModel model) {
        for (Component c : container.getComponents()) {
            if (c instanceof JTable table && table.getModel() == model) {
                return table;
            }
            if (c instanceof Container nested) {
                JTable t = findTableByModel(nested, model);
                if (t != null) {
                    return t;
                }
            }
        }
        return null;
    }

    private void clearForm() {
        studentIdField.setText("");
        studentNameField.setText("");
        genderCombo.setSelectedIndex(0);
        programLevelCombo.setSelectedIndex(0);
        scholarshipCheck.setSelected(false);
        medicalNeedCheck.setSelected(false);
        physicallyDisabledCheck.setSelected(false);
        preferredRoomTypeCombo.setSelectedIndex(0);
    }

    private void refreshUi() {
        totalRoomsLabel.setText("Total Rooms: " + allocationService.getTotalRooms());
        availableRoomsLabel.setText("Available: " + allocationService.getAvailableRoomsCount());
        allocatedRoomsLabel.setText("Allocated: " + allocationService.getAllocatedCount());

        roomTableModel.setRowCount(0);
        for (Room room : allocationService.getRooms()) {
            roomTableModel.addRow(new Object[]{
                    room.roomNumber,
                    room.type,
                    room.gender,
                    room.accessible,
                    room.occupied,
                    room.occupiedBy == null ? "-" : room.occupiedBy.name
            });
        }

        allocationTableModel.setRowCount(0);
        for (Allocation allocation : allocationService.getAllocations()) {
            allocationTableModel.addRow(new Object[]{
                    allocation.student.studentId,
                    allocation.student.name,
                    allocation.student.gender,
                    allocation.student.programLevel,
                    allocation.room.roomNumber,
                    allocation.room.type,
                    allocation.eligibilityReason
            });
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new HostelAllocationSystem().setVisible(true);
        });
    }

    enum Gender {
        MALE, FEMALE
    }

    enum ProgramLevel {
        UG, PG, PHD
    }

    enum RoomType {
        SINGLE, DOUBLE, TRIPLE
    }

    static class Student {
        private final String studentId;
        private final String name;
        private final Gender gender;
        private final ProgramLevel programLevel;
        private final boolean scholarship;
        private final boolean medicalNeed;
        private final boolean physicallyDisabled;
        private final RoomType preferredRoomType;

        public Student(String studentId, String name, Gender gender, ProgramLevel programLevel,
                       boolean scholarship, boolean medicalNeed, boolean physicallyDisabled,
                       RoomType preferredRoomType) {
            this.studentId = studentId;
            this.name = name;
            this.gender = gender;
            this.programLevel = programLevel;
            this.scholarship = scholarship;
            this.medicalNeed = medicalNeed;
            this.physicallyDisabled = physicallyDisabled;
            this.preferredRoomType = preferredRoomType;
        }

        public int priorityScore() {
            int score = 0;
            if (programLevel == ProgramLevel.PHD) score += 30;
            if (programLevel == ProgramLevel.PG) score += 20;
            if (scholarship) score += 15;
            if (medicalNeed) score += 35;
            if (physicallyDisabled) score += 40;
            return score;
        }
    }

    static class Room {
        private final String roomNumber;
        private final RoomType type;
        private final Gender gender;
        private final boolean accessible;
        private boolean occupied;
        private Student occupiedBy;

        public Room(String roomNumber, RoomType type, Gender gender, boolean accessible) {
            this.roomNumber = roomNumber;
            this.type = type;
            this.gender = gender;
            this.accessible = accessible;
            this.occupied = false;
            this.occupiedBy = null;
        }
    }

    static class Allocation {
        private final Student student;
        private final Room room;
        private final String eligibilityReason;

        public Allocation(Student student, Room room, String eligibilityReason) {
            this.student = student;
            this.room = room;
            this.eligibilityReason = eligibilityReason;
        }
    }

    static class AllocationResult {
        private final boolean success;
        private final Room room;
        private final String message;

        public AllocationResult(boolean success, Room room, String message) {
            this.success = success;
            this.room = room;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public Room getRoom() {
            return room;
        }

        public String getMessage() {
            return message;
        }
    }

    static class HostelAllocationService {
        private final List<Room> rooms = new ArrayList<>();
        private final Map<String, Allocation> allocationsByStudentId = new HashMap<>();

        public void addRoom(Room room) {
            rooms.add(room);
        }

        public List<Room> getRooms() {
            return rooms;
        }

        public List<Allocation> getAllocations() {
            return new ArrayList<>(allocationsByStudentId.values());
        }

        public boolean hasAllocation(String studentId) {
            return allocationsByStudentId.containsKey(studentId);
        }

        public int getTotalRooms() {
            return rooms.size();
        }

        public int getAvailableRoomsCount() {
            int count = 0;
            for (Room room : rooms) {
                if (!room.occupied) count++;
            }
            return count;
        }

        public int getAllocatedCount() {
            return allocationsByStudentId.size();
        }

        public AllocationResult allocateRoom(Student student) {
            List<Room> candidateRooms = new ArrayList<>();
            for (Room room : rooms) {
                if (room.occupied) continue;
                if (room.gender != student.gender) continue;
                if (student.physicallyDisabled && !room.accessible) continue;
                candidateRooms.add(room);
            }

            if (candidateRooms.isEmpty()) {
                return new AllocationResult(false, null,
                        "No eligible room found for student criteria.");
            }

            candidateRooms.sort((a, b) -> compareRoomPriority(a, b, student));
            Room selected = candidateRooms.get(0);

            selected.occupied = true;
            selected.occupiedBy = student;

            String reason = buildEligibilityReason(student, selected);
            allocationsByStudentId.put(student.studentId, new Allocation(student, selected, reason));

            return new AllocationResult(true, selected, "Allocation successful");
        }

        private int compareRoomPriority(Room r1, Room r2, Student student) {
            int score1 = roomMatchScore(r1, student);
            int score2 = roomMatchScore(r2, student);
            return Integer.compare(score2, score1);
        }

        private int roomMatchScore(Room room, Student student) {
            int score = student.priorityScore();

            if (room.type == student.preferredRoomType) {
                score += 50;
            } else {
                score += switch (student.preferredRoomType) {
                    case SINGLE -> room.type == RoomType.DOUBLE ? 25 : 10;
                    case DOUBLE -> room.type == RoomType.SINGLE || room.type == RoomType.TRIPLE ? 20 : 0;
                    case TRIPLE -> room.type == RoomType.DOUBLE ? 25 : 10;
                };
            }

            if (student.medicalNeed && room.accessible) {
                score += 20;
            }

            return score;
        }

        private String buildEligibilityReason(Student student, Room room) {
            List<String> reasons = new ArrayList<>(Arrays.asList(
                    "Gender-compatible",
                    "Program=" + student.programLevel,
                    "Preferred=" + student.preferredRoomType
            ));

            if (student.scholarship) reasons.add("Scholarship priority");
            if (student.medicalNeed) reasons.add("Medical need considered");
            if (student.physicallyDisabled) reasons.add("Accessible room mandatory");
            reasons.add("Allocated=" + room.roomNumber);

            return String.join(" | ", reasons);
        }

        public boolean releaseRoom(String studentId) {
            Allocation allocation = allocationsByStudentId.remove(studentId);
            if (allocation == null) {
                return false;
            }
            allocation.room.occupied = false;
            allocation.room.occupiedBy = null;
            return true;
        }
    }
}
