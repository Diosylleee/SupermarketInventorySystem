import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class SupermarketInventorySystem extends JFrame {
    private ArrayList<InventoryItem> products = new ArrayList<InventoryItem>();
    private ArrayList<InventoryItem> displayedProducts = new ArrayList<InventoryItem>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel summaryLabel;
    private JLabel lowStockLabel, healthyLabel, valueLabel, footer;
    private JPanel charts;
    private String sortInfo = "Merge Sort ready";
    private JTextField searchField;
    private JComboBox<String> storeFilter;

    private final String historicalFile = "store_inventory.csv";
    private final String currentFile = "current_inventory.csv";

    private final Color ink = new Color(35, 42, 52);
    private final Color muted = new Color(105, 115, 128);
    private final Color line = new Color(226, 231, 237);
    private final Color canvas = new Color(238, 245, 241);
    private final Color accent = new Color(24, 86, 65);
    private final Color warning = new Color(180, 83, 9);

    public SupermarketInventorySystem() {
        setTitle("Supermarket Inventory");
        setSize(1360, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(canvas);
        setLayout(new BorderLayout(0, 0));

        buildInterface();
        loadInventory();
        refreshTable();
    }

    private void buildInterface() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(canvas);
        page.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        add(page, BorderLayout.CENTER);
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(accent);
        nav.setBorder(BorderFactory.createEmptyBorder(28, 12, 20, 12));
        nav.setPreferredSize(new Dimension(158, 0));
        JLabel brand = new JLabel("<html>Supermarket<br>Inventory</html>");
        brand.setFont(new Font("SansSerif", Font.BOLD, 21));
        brand.setForeground(Color.WHITE);
        nav.add(brand); nav.add(Box.createVerticalStrut(32));
        nav.add(navButton("Dashboard", e -> { charts.setVisible(!charts.isVisible()); charts.getParent().revalidate(); }));
        nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("Inventory", e -> { searchField.setText(""); storeFilter.setSelectedIndex(0); refreshTable(); }));
        nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("Low Stock", e -> showLowStockOnly()));
        nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("Save Inventory", e -> saveInventory()));
        nav.add(Box.createVerticalGlue());
        JLabel version = new JLabel("Version 1.0"); version.setForeground(Color.WHITE); nav.add(version);
        add(nav, BorderLayout.WEST);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setBackground(accent);
        heading.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Supermarket Inventory");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Current combined stock overview across Urban and Suburban stores");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(215, 235, 225));
        JPanel headingText = new JPanel(new GridLayout(2, 1, 0, 4));
        headingText.setOpaque(false);
        headingText.add(title);
        headingText.add(subtitle);
        heading.add(headingText, BorderLayout.WEST);
        page.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        page.add(center, BorderLayout.CENTER);

        JPanel overview = new JPanel(new GridLayout(1, 4, 10, 0));
        overview.setOpaque(false);
        summaryLabel = new JLabel("0");
        lowStockLabel = new JLabel("0");
        overview.add(makeMetric(summaryLabel, "PRODUCT ENTRIES"));
        overview.add(makeMetric(lowStockLabel, "NEEDS REPLENISHMENT"));
        healthyLabel = new JLabel("0"); valueLabel = new JLabel("0.00");
        overview.add(makeMetric(healthyLabel, "IN STOCK"));
        overview.add(makeMetric(valueLabel, "INVENTORY VALUE"));
        JPanel dashboard = new JPanel(new BorderLayout(0, 10)); dashboard.setOpaque(false);
        dashboard.add(overview, BorderLayout.NORTH);
        charts = new JPanel(new GridLayout(1, 2, 10, 0)); charts.setOpaque(false);
        charts.add(new InventoryChart(true)); charts.add(new InventoryChart(false));
        dashboard.add(charts, BorderLayout.CENTER);
        center.add(dashboard, BorderLayout.NORTH);
        footer = new JLabel("Merge Sort ready"); footer.setForeground(muted);
        page.add(footer, BorderLayout.SOUTH);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(line),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        center.add(tablePanel, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.setOpaque(false);
        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setToolTipText("Search product name");
        searchField.getAccessibleContext().setAccessibleName("Search product name");
        searchField.setPreferredSize(new Dimension(155, 34));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(line),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });

        storeFilter = new JComboBox<String>(new String[] {"All store types", "Urban", "Suburban"});
        storeFilter.setFont(new Font("SansSerif", Font.PLAIN, 12));
        storeFilter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshTable(); }
        });

        JPanel leftControls = new JPanel(new BorderLayout(8, 0));
        leftControls.setOpaque(false);
        JLabel searchLabel = new JLabel("Search");
        searchLabel.setForeground(muted);
        leftControls.add(searchLabel, BorderLayout.WEST);
        leftControls.add(searchField, BorderLayout.CENTER);
        leftControls.add(storeFilter, BorderLayout.EAST);
        controls.add(leftControls, BorderLayout.WEST);

        JPanel sortControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        sortControls.setOpaque(false);
        sortControls.add(makeButton("Name A-Z", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { sortProducts(1, true); }
        }));
        sortControls.add(makeButton("Price", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { choosePriceOrder(); }
        }));
        sortControls.add(makeButton("Stock", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { chooseStockOrder(); }
        }));
        controls.add(sortControls, BorderLayout.EAST);
        tablePanel.add(controls, BorderLayout.NORTH);

        String[] columns = {"Product", "Store Type", "Unit Price", "Current Stock", "Reorder Level", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isCellSelected(row, column)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(244, 249, 246));
                    c.setForeground(ink);
                    if (column == 5) {
                        String status = String.valueOf(getValueAt(row, column));
                        c.setForeground(status.equals("Out of Stock") ? new Color(175, 38, 48) : status.equals("Replenish") ? warning : accent);
                    }
                }
                c.setFont(getFont().deriveFont(column == 5 ? Font.BOLD : Font.PLAIN));
                if (c instanceof JComponent) ((JComponent)c).setToolTipText(String.valueOf(getValueAt(row, column)));
                return c;
            }
        };
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(ink);
        table.setRowHeight(38);
        table.setSelectionBackground(new Color(230, 240, 235));
        table.setSelectionForeground(ink);
        table.setShowVerticalLines(false);
        table.setGridColor(line);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBackground(accent);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.setAutoCreateRowSorter(false);
        int[] widths = {350, 115, 105, 115, 115, 145};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D) g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(getBackground()); a.fillRect(0,0,getWidth(),getHeight());
                String t = getText(); Color c = t.equals("Out of Stock") ? new Color(175,38,48) : t.equals("Replenish") ? warning : accent;
                int w = Math.min(getWidth()-4, a.getFontMetrics(getFont()).stringWidth(t)+20);
                a.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),28));
                a.fillRoundRect((getWidth()-w)/2,5,w,getHeight()-10,20,20);
                a.setColor(c); a.setFont(getFont()); FontMetrics fm=a.getFontMetrics();
                a.drawString(t,(getWidth()-fm.stringWidth(t))/2,(getHeight()-fm.getHeight())/2+fm.getAscent()); a.dispose();
            }
        };
        statusRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(5).setCellRenderer(statusRenderer);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(right);
        table.getColumnModel().getColumn(3).setCellRenderer(right);
        table.getColumnModel().getColumn(4).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(line));
        tablePanel.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(makeButton("Add Product", true, new ActionListener() {
            public void actionPerformed(ActionEvent e) { addProduct(); }
        }));
        actions.add(makeButton("Edit", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { editProduct(); }
        }));
        actions.add(makeButton("Restock", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { restockProduct(); }
        }));
        actions.add(makeButton("Delete", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { deleteProduct(); }
        }));
        actions.add(makeButton("Low Stock", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { showLowStockOnly(); }
        }));
        actions.add(makeButton("Show All", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                storeFilter.setSelectedIndex(0);
                refreshTable();
            }
        }));
        actions.add(makeButton("Save", false, new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveInventory(); }
        }));
        tablePanel.add(actions, BorderLayout.SOUTH);
    }

    private JButton navButton(String text, ActionListener action) {
        JButton b = makeButton(text, true, action);
        b.setMaximumSize(new Dimension(134, 40)); b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT); return b;
    }

    private void updateDashboard() {
        int low=0; double value=0;
        for (InventoryItem p : products) { if(p.stock<=p.reorder) low++; value += p.price*p.stock; }
        summaryLabel.setText(String.format(Locale.US,"%,d",products.size()));
        lowStockLabel.setText(String.format(Locale.US,"%,d",low));
        healthyLabel.setText(String.format(Locale.US,"%,d",products.size()-low));
        valueLabel.setText(String.format(Locale.US,"%,.2f",value));
        valueLabel.setFont(valueLabel.getFont().deriveFont(19f));
        footer.setText(sortInfo + "   |   Showing " + displayedProducts.size() + " of " + products.size() + " entries");
        for (Component c : charts.getComponents()) c.repaint();
    }

    private class InventoryChart extends JPanel {
        private final boolean health;
        InventoryChart(boolean health) { this.health=health; setBackground(Color.WHITE); setPreferredSize(new Dimension(250,125)); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(ink); a.setFont(new Font("SansSerif",Font.BOLD,13));
            a.drawString(health?"Inventory health":"Stock units by store type",14,19);
            long urban=0, suburban=0; int low=0;
            for(InventoryItem p:products){if(p.stock<=p.reorder)low++; if("Urban".equalsIgnoreCase(p.storeType))urban+=p.stock; else if("Suburban".equalsIgnoreCase(p.storeType))suburban+=p.stock;}
            a.setFont(new Font("SansSerif",Font.PLAIN,12));
            if(health){
                double ratio=products.isEmpty()?0:(products.size()-low)/(double)products.size();
                a.setColor(products.isEmpty()?line:warning); a.fillOval(18,30,80,80);
                a.setColor(accent); a.fillArc(18,30,80,80,90,(int)Math.round(-360*ratio));
                a.setColor(Color.WHITE); a.fillOval(31,43,54,54);
                a.setColor(ink); String pct=String.format(Locale.US,"%.0f%%",ratio*100); a.drawString(pct,58-a.getFontMetrics().stringWidth(pct)/2,74);
                a.setColor(accent); a.fillRect(115,48,10,10); a.setColor(ink); a.drawString("In stock: "+(products.size()-low),132,58);
                a.setColor(warning); a.fillRect(115,76,10,10); a.setColor(ink); a.drawString("Replenish: "+low,132,86);
            } else {
                long max=Math.max(1,Math.max(urban,suburban)); int width=Math.max(1,getWidth()-125);
                long[] values={urban,suburban}; String[] labels={"Urban","Suburban"};
                for(int i=0;i<2;i++){int y=39+i*39; a.setColor(ink); a.drawString(labels[i]+"  "+String.format(Locale.US,"%,d",values[i]),14,y); a.setColor(line); a.fillRoundRect(14,y+5,width,10,8,8); a.setColor(i==0?accent:new Color(100,155,130)); a.fillRoundRect(14,y+5,(int)(width*(values[i]/(double)max)),10,8,8);}
            } a.dispose();
        }
    }

    private JPanel makeMetric(JLabel value, String caption) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(4, 0, 0, 0, caption.equals("NEEDS REPLENISHMENT") ? warning : accent),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        value.setFont(new Font("SansSerif", Font.BOLD, 32));
        value.setForeground(caption.equals("NEEDS REPLENISHMENT") ? warning : accent);
        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(muted);
        panel.add(label, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    private JButton makeButton(String text, boolean primary, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(primary ? accent : line),
            BorderFactory.createEmptyBorder(8, 13, 8, 13)
        ));
        final boolean filled = primary || text.equals("Save");
        final Color normal = filled ? accent : Color.WHITE;
        button.setBackground(normal);
        button.setForeground(filled ? Color.WHITE : text.equals("Delete") ? new Color(175, 38, 48) : ink);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(filled ? new Color(35, 112, 83) : new Color(229, 240, 233)); }
            public void mouseExited(MouseEvent e) { button.setBackground(normal); }
        });
        button.addActionListener(action);
        return button;
    }

    private void loadInventory() {
        File saved = new File(currentFile);
        if (saved.exists()) {
            loadCurrentSnapshot();
        } else {
            loadHistoricalSnapshot();
        }
    }

      private void loadHistoricalSnapshot() {
        HashMap<String, InventoryItem> latestByStoreProduct =
            new HashMap<String, InventoryItem>();

        try {
            BufferedReader reader = new BufferedReader(new FileReader(historicalFile));
            reader.readLine(); 
                        String line;
            while ((line = reader.readLine()) != null) {
                ArrayList<String> values = splitCSV(line);
                if (values.size() < 10) continue;

                InventoryItem item = new InventoryItem();
                item.date = values.get(0).trim();
                item.storeId = values.get(1).trim();
                item.name = values.get(3).trim();
                item.category = values.get(4).trim();
                item.supplier = values.get(5).trim();
                item.storeType = values.get(6).trim();
                item.price = Double.parseDouble(values.get(7).trim());
                item.stock = Integer.parseInt(values.get(8).trim());
                item.reorder = Integer.parseInt(values.get(9).trim());

                String key = item.storeId.toLowerCase() + "|" + item.name.toLowerCase();
                InventoryItem old = latestByStoreProduct.get(key);
                if (old == null || item.date.compareTo(old.date) > 0) {
                    latestByStoreProduct.put(key, item);
                }
            }
            reader.close();

            HashMap<String, InventoryItem> combined = new HashMap<String, InventoryItem>();
            for (InventoryItem item : latestByStoreProduct.values()) {
                String key = item.name.toLowerCase() + "|" + item.storeType.toLowerCase();
                InventoryItem total = combined.get(key);
                if (total == null) {
                    total = new InventoryItem();
                    total.name = item.name;
                    total.category = item.category;
                    total.supplier = item.supplier;
                    total.storeType = item.storeType;
                    total.price = item.price;
                    total.stock = 0;
                    total.reorder = 0;
                    combined.put(key, total);
                }
                total.stock += item.stock;
                total.reorder += item.reorder;
            }
            products.clear();
            products.addAll(combined.values());
            sortProducts(1, true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Could not load " + historicalFile + ". Keep it in the same folder as the Java file.\\n" + e.getMessage(),
                "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCurrentSnapshot() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(currentFile));
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                ArrayList<String> v = splitCSV(line);
                if (v.size() < 6) continue;
                InventoryItem item = new InventoryItem();
                item.name = v.get(0);
                item.category = v.get(1);
                item.storeType = v.get(2);
                item.price = Double.parseDouble(v.get(3));
                item.stock = Integer.parseInt(v.get(4));
                item.reorder = Integer.parseInt(v.get(5));
                products.add(item);
            }
            reader.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not load saved current inventory: " + e.getMessage());
        }
    }

    private ArrayList<String> splitCSV(String line) {
        ArrayList<String> values = new ArrayList<String>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(c);
            }
        }
        values.add(value.toString());
        return values;
    }

    private void refreshTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        displayedProducts.clear();

        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        String type = storeFilter == null ? "All store types" :
            (String) storeFilter.getSelectedItem();

        int lowCount = 0;
        for (InventoryItem p : products) {
            boolean low = p.stock <= p.reorder;
            if (low) lowCount++;
            boolean matchesSearch = p.name.toLowerCase().contains(query);
            boolean matchesType = type == null || type.equals("All store types")
                || p.storeType.equalsIgnoreCase(type);
            if (matchesSearch && matchesType) {
                displayedProducts.add(p);
                Object[] row = {
                    p.name, p.storeType,
                    String.format(Locale.US, "%.2f", p.price),
                    p.stock, p.reorder,
                    p.stock == 0 ? "Out of Stock" : low ? "Replenish" : "In Stock"
                };
                tableModel.addRow(row);
            }
        }
        summaryLabel.setText(String.valueOf(products.size()));
        updateDashboard();
    }

    private void showLowStockOnly() {
        tableModel.setRowCount(0);
        displayedProducts.clear();
        String type = (String) storeFilter.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();
        int lowCount = 0;
        for (InventoryItem p : products) {
            if (p.stock <= p.reorder
                    && p.name.toLowerCase().contains(query)
                    && (type.equals("All store types") || p.storeType.equalsIgnoreCase(type))) {
                displayedProducts.add(p);
                tableModel.addRow(new Object[] {
                    p.name, p.storeType, String.format(Locale.US, "%.2f", p.price),
                    p.stock, p.reorder, p.stock == 0 ? "Out of Stock" : "Replenish"
                });
                lowCount++;
            }
        }
        updateDashboard();
    }

    private int selectedProductIndex() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return -1;
        }
        return products.indexOf(displayedProducts.get(row));
    }

    private void addProduct() {
        InventoryItem item = productDialog(null);
        if (item == null) return;
        if (findProduct(item.name, item.storeType, null) >= 0) {
            JOptionPane.showMessageDialog(this, "This product already exists for that store type.");
            return;
        }
        products.add(item);
        refreshTable();
    }

    private void editProduct() {
        int index = selectedProductIndex();
        if (index < 0) return;
        InventoryItem old = products.get(index);
        InventoryItem edited = productDialog(old);
        if (edited == null) return;
        if (findProduct(edited.name, edited.storeType, old) >= 0) {
            JOptionPane.showMessageDialog(this, "This product already exists for that store type.");
            return;
        }
        products.set(index, edited);
        refreshTable();
    }

    private InventoryItem productDialog(InventoryItem old) {
        JTextField name = new JTextField(old == null ? "" : old.name);
        JTextField price = new JTextField(old == null ? "" : String.valueOf(old.price));
        JTextField stock = new JTextField(old == null ? "" : String.valueOf(old.stock));
        JTextField reorder = new JTextField(old == null ? "" : String.valueOf(old.reorder));
        String[] types = {"Urban", "Suburban"};
        JComboBox<String> type = new JComboBox<String>(types);
        if (old != null) type.setSelectedItem(old.storeType);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Product name")); panel.add(name);
        panel.add(new JLabel("Store type")); panel.add(type);
        panel.add(new JLabel("Unit price")); panel.add(price);
        panel.add(new JLabel("Current stock")); panel.add(stock);
        panel.add(new JLabel("Reorder level")); panel.add(reorder);

        int result = JOptionPane.showConfirmDialog(this, panel,
            old == null ? "Add Product" : "Edit Product",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;

        try {
            InventoryItem item = new InventoryItem();
            item.name = name.getText().trim();
            item.storeType = (String) type.getSelectedItem();
            item.price = Double.parseDouble(price.getText().trim());
            item.stock = Integer.parseInt(stock.getText().trim());
            item.reorder = Integer.parseInt(reorder.getText().trim());
            item.category = old == null ? "" : old.category;
            if (item.name.length() == 0 || item.price < 0 || item.stock < 0 || item.reorder < 0)
                throw new Exception();
            return item;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a product name and valid non-negative numbers.");
            return null;
        }
    }

    private int findProduct(String name, String type, InventoryItem except) {
        for (int i = 0; i < products.size(); i++) {
            InventoryItem p = products.get(i);
            if (p != except && p.name.equalsIgnoreCase(name)
                    && p.storeType.equalsIgnoreCase(type)) return i;
        }
        return -1;
    }

    private void restockProduct() {
        int index = selectedProductIndex();
        if (index < 0) return;
        String amount = JOptionPane.showInputDialog(this, "Quantity to add:");
        if (amount == null) return;
        try {
            int quantity = Integer.parseInt(amount.trim());
            if (quantity <= 0) throw new Exception();
            products.get(index).stock += quantity;
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a positive whole number.");
        }
    }

    private void deleteProduct() {
        int index = selectedProductIndex();
        if (index < 0) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete this product entry?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            products.remove(index);
            refreshTable();
        }
    }

    private void choosePriceOrder() {
        Object[] choices = {"Lowest to Highest", "Highest to Lowest"};
        int choice = JOptionPane.showOptionDialog(this, "Choose price order:",
            "Sort by Price", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, choices, choices[0]);
        if (choice == 0) sortProducts(2, true);
        else if (choice == 1) sortProducts(2, false);
    }

    private void chooseStockOrder() {
        Object[] choices = {"Lowest to Highest", "Highest to Lowest"};
        int choice = JOptionPane.showOptionDialog(this, "Choose stock order:",
            "Sort by Stock", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, choices, choices[0]);
        if (choice == 0) sortProducts(3, true);
        else if (choice == 1) sortProducts(3, false);
    }

       private void sortProducts(int sortType, boolean ascending) {
        long start = System.nanoTime();
        products = mergeSort(products, sortType, ascending);
        sortInfo = String.format(Locale.US, "Merge Sort: %.3f ms | %s %s", (System.nanoTime()-start)/1000000.0, sortType==1?"Name":sortType==2?"Price":"Stock", ascending?"ascending":"descending");
        refreshTable();
    }

    private ArrayList<InventoryItem> mergeSort(ArrayList<InventoryItem> list,
                                                int sortType, boolean ascending) {
                if (list.size() <= 1) {
            return list;
        }

               int middle = list.size() / 2;
        ArrayList<InventoryItem> left = new ArrayList<InventoryItem>();
        ArrayList<InventoryItem> right = new ArrayList<InventoryItem>();

        for (int i = 0; i < middle; i++) {
            left.add(list.get(i));
        }

        for (int i = middle; i < list.size(); i++) {
            right.add(list.get(i));
        }

       
               left = mergeSort(left, sortType, ascending);
        right = mergeSort(right, sortType, ascending);

        
        return merge(left, right, sortType, ascending);
    }

    private ArrayList<InventoryItem> merge(ArrayList<InventoryItem> left,
                                            ArrayList<InventoryItem> right,
                                            int sortType, boolean ascending) {
        ArrayList<InventoryItem> result = new ArrayList<InventoryItem>();
        int i = 0;
        int j = 0;

        
        while (i < left.size() && j < right.size()) {
            int comparison = compare(left.get(i), right.get(j), sortType);
            boolean takeLeft = ascending ? comparison <= 0 : comparison >= 0;

            if (takeLeft) {
                result.add(left.get(i));
                i++;
            } else {
                result.add(right.get(j));
                j++;
            }
        }

        
        while (i < left.size()) {
            result.add(left.get(i));
            i++;
        }

        
        while (j < right.size()) {
            result.add(right.get(j));
            j++;
        }

        return result;
    }

    private int compare(InventoryItem a, InventoryItem b, int type) {
        if (type == 1) {
            return a.name.compareToIgnoreCase(b.name);
        } else if (type == 2) {
            if (a.price < b.price) return -1;
            if (a.price > b.price) return 1;
            return 0;
        } else {
            if (a.stock < b.stock) return -1;
            if (a.stock > b.stock) return 1;
            return 0;
        }
    }

    private void saveInventory() {
        try {
            PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(currentFile)));
            writer.println("product_name,category,store_type,unit_price,current_stock,reorder_level");
            for (InventoryItem p : products) {
                writer.println(csv(p.name) + "," + csv(p.category) + "," + csv(p.storeType)
                    + "," + p.price + "," + p.stock + "," + p.reorder);
            }
            writer.close();
            JOptionPane.showMessageDialog(this, "Current inventory saved successfully.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not save inventory: " + e.getMessage());
        }
    }

    private String csv(String value) {
        if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        UIManager.put("Panel.background", new Color(238, 245, 241));
        UIManager.put("OptionPane.background", new Color(238, 245, 241));
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                SupermarketInventorySystem app = new SupermarketInventorySystem();
                app.setVisible(true);
            }
        });
    }
}

class InventoryItem {
    String date;
    String storeId;
    String sku;
    String name;
    String category;
    String supplier;
    String storeType;
    double price;
    int stock;
    int reorder;
}
