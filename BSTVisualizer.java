
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;



class TreeNode {
    int data;
    TreeNode left, right;
    int x, y;
    boolean highlight = false;
    Color color = new Color(52, 152, 219);

    TreeNode(int data) { this.data = data; }
}

class TreePanel extends JPanel {
    private TreeNode root;
    private final int NODE_SIZE = 45;
    private final int LEVEL_HEIGHT = 80;

    public TreePanel() {
        setBackground(new Color(245, 249, 255));
    }

    public void setRoot(TreeNode root) {
        this.root = root;
        repaint();
    }

    public void animateTraversal(List<TreeNode> nodes) {
        if (nodes == null || nodes.isEmpty()) return;
        resetHighlights(root);
        new Thread(() -> {
            try {
                for (TreeNode node : nodes) {
                    node.highlight = true;
                    node.color = new Color(46, 204, 113);
                    repaintOnEDT();
                    Thread.sleep(550);
                    node.highlight = false;
                    node.color = new Color(52, 152, 219);
                    repaintOnEDT();
                }
            } catch (InterruptedException ignored) {}
        }).start();
    }

    private void repaintOnEDT() {
        if (SwingUtilities.isEventDispatchThread()) repaint();
        else SwingUtilities.invokeLater(this::repaint);
    }

    private void resetHighlights(TreeNode node) {
        if (node == null) return;
        node.highlight = false;
        node.color = new Color(52, 152, 219);
        resetHighlights(node.left);
        resetHighlights(node.right);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (root != null) {
            calculatePositions(root, getWidth() / 2, 70, Math.max(60, getWidth() / 4));
            drawTree(g, root);
        } else {
            g.setColor(new Color(150, 150, 150));
            g.setFont(new Font("Segoe UI", Font.ITALIC, 15));
            String hint = "Insert values to build your Binary Search Tree.";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2, getHeight() / 2);
        }
    }

    private void calculatePositions(TreeNode node, int x, int y, int gap) {
        if (node == null) return;
        node.x = x;
        node.y = y;
        if (node.left != null) calculatePositions(node.left, x - gap, y + LEVEL_HEIGHT, gap / 2);
        if (node.right != null) calculatePositions(node.right, x + gap, y + LEVEL_HEIGHT, gap / 2);
    }

    private void drawTree(Graphics2D g2, TreeNode node) {
        if (node == null) return;

        g2.setStroke(new BasicStroke(2));
        g2.setColor(new Color(180, 180, 180));
        if (node.left != null) {
            g2.drawLine(node.x, node.y, node.left.x, node.left.y);
            drawTree(g2, node.left);
        }
        if (node.right != null) {
            g2.drawLine(node.x, node.y, node.right.x, node.right.y);
            drawTree(g2, node.right);
        }

        // Node circle
        g2.setColor(node.color);
        g2.fillOval(node.x - NODE_SIZE / 2, node.y - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);

        // Border
        g2.setColor(node.highlight ? Color.ORANGE.darker() : Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(node.highlight ? 3f : 1.8f));
        g2.drawOval(node.x - NODE_SIZE / 2, node.y - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);

        // Text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        String text = String.valueOf(node.data);
        g2.drawString(text, node.x - fm.stringWidth(text) / 2, node.y + fm.getAscent() / 3);
    }
}

public class BSTVisualizer extends JFrame {
    private TreeNode root;
    private final TreePanel treePanel;
    private final JTextField inputField;
    private final JTextArea infoArea;

    public BSTVisualizer() {
        setTitle("🌳 Modern BST Visualizer");
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER PANEL
        JLabel title = new JLabel("Binary Search Tree Visualizer", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setOpaque(true);
        title.setBackground(new Color(41, 128, 185));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(title, BorderLayout.NORTH);

        // MAIN TREE PANEL
        treePanel = new TreePanel();
        add(treePanel, BorderLayout.CENTER);

        // SIDEBAR (info area)
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBackground(new Color(236, 240, 245));

        JLabel sideTitle = new JLabel("📋 Info Panel", SwingConstants.CENTER);
        sideTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sideTitle.setForeground(new Color(44, 62, 80));
        sideTitle.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));
        sidebar.add(sideTitle, BorderLayout.NORTH);

        infoArea = new JTextArea();
        infoArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        infoArea.setEditable(false);
        infoArea.setBackground(new Color(247, 249, 252));
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.add(new JScrollPane(infoArea), BorderLayout.CENTER);

        add(sidebar, BorderLayout.EAST);

        // CONTROL PANEL
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        controlPanel.setBackground(new Color(240, 245, 250));

        inputField = new JTextField(8);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton insertBtn = createButton("Insert", new Color(52, 152, 219));
        JButton deleteBtn = createButton("Delete", new Color(231, 76, 60));
        JButton searchBtn = createButton("Search", new Color(155, 89, 182));
        JButton clearBtn = createButton("Clear", new Color(44, 62, 80));
        JButton inOrderBtn = createButton("Inorder", new Color(241, 196, 15));
        JButton preOrderBtn = createButton("Preorder", new Color(230, 126, 34));
        JButton postOrderBtn = createButton("Postorder", new Color(46, 204, 113));

        controlPanel.add(new JLabel("Enter value:"));
        controlPanel.add(inputField);
        controlPanel.add(insertBtn);
        controlPanel.add(deleteBtn);
        controlPanel.add(searchBtn);
        controlPanel.add(clearBtn);
        controlPanel.add(inOrderBtn);
        controlPanel.add(preOrderBtn);
        controlPanel.add(postOrderBtn);

        add(controlPanel, BorderLayout.SOUTH);

        // ACTIONS
        insertBtn.addActionListener(e -> insertNode());
        deleteBtn.addActionListener(e -> deleteNode());
        searchBtn.addActionListener(e -> searchNode());
        clearBtn.addActionListener(e -> { root = null; treePanel.setRoot(null); infoArea.setText(""); });
        inOrderBtn.addActionListener(e -> showTraversal("inorder"));
        preOrderBtn.addActionListener(e -> showTraversal("preorder"));
        postOrderBtn.addActionListener(e -> showTraversal("postorder"));

        setVisible(true);
    }

    // -------- Helper Methods --------
    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(color.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(color); }
        });
        return btn;
    }

    // --- BST Core Logic ---
    private TreeNode insert(TreeNode node, int value) {
        if (node == null) return new TreeNode(value);
        if (value < node.data) node.left = insert(node.left, value);
        else if (value > node.data) node.right = insert(node.right, value);
        return node;
    }

    private TreeNode delete(TreeNode node, int value) {
        if (node == null) return null;
        if (value < node.data) node.left = delete(node.left, value);
        else if (value > node.data) node.right = delete(node.right, value);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            TreeNode min = findMin(node.right);
            node.data = min.data;
            node.right = delete(node.right, min.data);
        }
        return node;
    }

    private TreeNode findMin(TreeNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private boolean search(TreeNode node, int value) {
        if (node == null) return false;
        if (value == node.data) return true;
        return value < node.data ? search(node.left, value) : search(node.right, value);
    }

    private void inorder(TreeNode node, List<TreeNode> list) {
        if (node == null) return;
        inorder(node.left, list);
        list.add(node);
        inorder(node.right, list);
    }
    private void preorder(TreeNode node, List<TreeNode> list) {
        if (node == null) return;
        list.add(node);
        preorder(node.left, list);
        preorder(node.right, list);
    }
    private void postorder(TreeNode node, List<TreeNode> list) {
        if (node == null) return;
        postorder(node.left, list);
        postorder(node.right, list);
        list.add(node);
    }

    private void insertNode() {
        try {
            int val = Integer.parseInt(inputField.getText().trim());
            root = insert(root, val);
            treePanel.setRoot(root);
            infoArea.setText("✅ Inserted: " + val + "\nHeight: " + getHeight(root) + " | Nodes: " + countNodes(root));
            inputField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a valid integer.");
        }
    }

    private void deleteNode() {
        try {
            int val = Integer.parseInt(inputField.getText().trim());
            if (!search(root, val)) {
                infoArea.setText("❌ Value not found: " + val);
                return;
            }
            root = delete(root, val);
            treePanel.setRoot(root);
            infoArea.setText("🗑 Deleted: " + val + "\nHeight: " + getHeight(root) + " | Nodes: " + countNodes(root));
            inputField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a valid integer.");
        }
    }

    private void searchNode() {
        try {
            int val = Integer.parseInt(inputField.getText().trim());
            boolean found = search(root, val);
            infoArea.setText(found ? "✅ Found: " + val : "❌ Not Found: " + val);
            inputField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a valid integer.");
        }
    }

    private void showTraversal(String type) {
        if (root == null) {
            infoArea.setText("Tree is empty. Insert nodes first.");
            return;
        }
        List<TreeNode> list = new ArrayList<>();
        switch (type) {
            case "inorder" -> inorder(root, list);
            case "preorder" -> preorder(root, list);
            case "postorder" -> postorder(root, list);
        }
        infoArea.setText("🧭 " + type.toUpperCase() + " Traversal:\n" + getTraversalString(list));
        treePanel.animateTraversal(list);
    }

    private String getTraversalString(List<TreeNode> list) {
        StringBuilder sb = new StringBuilder();
        for (TreeNode n : list) sb.append(n.data).append(" ");
        return sb.toString().trim();
    }

    private int getHeight(TreeNode node) {
        if (node == null) return 0;
        return 1 + Math.max(getHeight(node.left), getHeight(node.right));
    }

    private int countNodes(TreeNode node) {
        if (node == null) return 0;
        return 1 + countNodes(node.left) + countNodes(node.right);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BSTVisualizer::new);
    }
}
