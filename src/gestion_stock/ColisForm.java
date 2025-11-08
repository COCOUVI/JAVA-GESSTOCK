/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gestion_Stock;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import com.program.properties.MyDarkerLaf;

/**
 *
 * @author Daniel Sèdjro Yann QUENUM
 */

public class ColisForm extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ColisForm.class.getName());
    
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private Connection connection;
    private int selectedColisId = -1;
    /**
     * Creates new form ColisForm
     */
    public ColisForm() {
        this.setLocationRelativeTo(null);
        initComponents();
        initializeComponents();
        connectToDatabase();
        loadTypes();
        loadClients();
        loadColis();
        disableButtons();
}
private void initializeComponents() {
        // Initialiser le modèle de table
        tableModel = (DefaultTableModel) tableColis.getModel();
        sorter = new TableRowSorter<>(tableModel);
        tableColis.setRowSorter(sorter);
        
        // Ajouter le listener pour la sélection de ligne
        tableColis.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectColisFromTable();
            }
        });
        
        // Ajouter le listener pour la recherche dynamique
        txtRecherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterTable();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                filterTable();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                filterTable();
            }
        });
        
        // Ajouter les listeners pour les champs de texte
        DocumentListener fieldListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                checkFields();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                checkFields();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                checkFields();
            }
        };
        
        txtNom.getDocument().addDocumentListener(fieldListener);
    }
    
    private void connectToDatabase() {
        try {
            // Modifier ces paramètres selon votre configuration
            String url = "jdbc:mysql://localhost:3306/gestion_colis?serverTimezone=UTC";
            String user = "root";
            String password = "";
            
            connection = DriverManager.getConnection(url, user, password);
            logger.log(Level.INFO, "Connexion à la base de données réussie");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur de connexion à la base de données", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur de connexion à la base de données: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadTypes() {
        try {
            comboType.removeAllItems();
            comboType.addItem("Sélectionner un type");
            
            String query = "SELECT Id_type, Nom_type FROM types";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                comboType.addItem(rs.getString("Nom_type"));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du chargement des types", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du chargement des types: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadClients() {
        try {
            comboClient.removeAllItems();
            comboClient.addItem("Sélectionner un client");
            
            String query = "SELECT Id_client, Nom_prenom FROM client";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                comboClient.addItem(rs.getString("Nom_prenom"));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du chargement des clients", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du chargement des clients: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadColis() {
        try {
            tableModel.setRowCount(0); // Vider la table
            
            String query = "SELECT c.Reference, c.Nom_colis, c.Poids_colis, t.Nom_type as type_nom, cl.Nom_prenom as client_nom " +
                          "FROM colis c " +
                          "LEFT JOIN types t ON c.Id_type = t.Id_type " +
                          "LEFT JOIN client cl ON c.Id_client = cl.Id_client";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("Reference"),
                    rs.getString("Nom_colis"),
                    rs.getDouble("Poids_colis"),
                    rs.getString("type_nom"),
                    rs.getString("client_nom")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du chargement des colis", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du chargement des colis: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void filterTable() {
        String text = txtRecherche.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }
    
    private void checkFields() {
        boolean allFieldsFilled = !txtNom.getText().trim().isEmpty() &&
                                 spinnerPoids.getValue() != null &&
                                 comboType.getSelectedIndex() > 0 &&
                                 comboClient.getSelectedIndex() > 0;
        
        btnEnregistrer.setEnabled(allFieldsFilled && selectedColisId == -1);
    }
    
    private void disableButtons() {
        btnEnregistrer.setEnabled(false);
        btnModifier.setEnabled(false);
        btnSupprimer.setEnabled(false);
    }
    
    private void clearFields() {
        txtNom.setText("");
        spinnerPoids.setValue(0.0);
        comboType.setSelectedIndex(0);
        comboClient.setSelectedIndex(0);
        selectedColisId = -1;
    }
    
    private void selectColisFromTable() {
        int selectedRow = tableColis.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = tableColis.convertRowIndexToModel(selectedRow);
            selectedColisId = (int) tableModel.getValueAt(modelRow, 0);
            txtNom.setText(tableModel.getValueAt(modelRow, 1).toString());
            spinnerPoids.setValue(tableModel.getValueAt(modelRow, 2));
            
            // Trouver l'index du type et client dans les combobox
            String typeNom = tableModel.getValueAt(modelRow, 3).toString();
            String clientNom = tableModel.getValueAt(modelRow, 4).toString();
            
            for (int i = 0; i < comboType.getItemCount(); i++) {
                if (comboType.getItemAt(i).equals(typeNom)) {
                    comboType.setSelectedIndex(i);
                    break;
                }
            }
            
            for (int i = 0; i < comboClient.getItemCount(); i++) {
                if (comboClient.getItemAt(i).equals(clientNom)) {
                    comboClient.setSelectedIndex(i);
                    break;
                }
            }
            
            // Activer les boutons Modifier et Supprimer
            btnModifier.setEnabled(true);
            btnSupprimer.setEnabled(true);
            btnEnregistrer.setEnabled(false);
        }
    }
    
    private int getSelectedTypeId() {
        String selectedType = (String) comboType.getSelectedItem();
        if (selectedType == null || selectedType.equals("Sélectionner un type")) {
            return -1;
        }
        
        try {
            String query = "SELECT Id_type FROM types WHERE Nom_type = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, selectedType);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("Id_type");
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de l'ID du type", e);
        }
        
        return -1;
    }
    
    private int getSelectedClientId() {
        String selectedClient = (String) comboClient.getSelectedItem();
        if (selectedClient == null || selectedClient.equals("Sélectionner un client")) {
            return -1;
        }
        
        try {
            String query = "SELECT Id_client FROM client WHERE Nom_prenom = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, selectedClient);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("Id_client");
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la récupération de l'ID du client", e);
        }
        
        return -1;
    }

    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnEnregistrer = new javax.swing.JButton();
        btnModifier = new javax.swing.JButton();
        btnSupprimer = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        txtRecherche = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableColis = new javax.swing.JTable();
        comboClient = new javax.swing.JComboBox<>();
        comboType = new javax.swing.JComboBox<>();
        spinnerPoids = new javax.swing.JSpinner();
        txtNom = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("GESTION DES COLIS"));

        jLabel1.setText("Nom :");

        jLabel2.setText("Poids :");

        jLabel3.setText("Type :");

        jLabel4.setText("Client :");

        btnEnregistrer.setText("Enregistrer");
        btnEnregistrer.setEnabled(false);
        btnEnregistrer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEnregistrerActionPerformed(evt);
            }
        });

        btnModifier.setText("Modifier");
        btnModifier.setEnabled(false);
        btnModifier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModifierActionPerformed(evt);
            }
        });

        btnSupprimer.setText("Supprimer");
        btnSupprimer.setEnabled(false);
        btnSupprimer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSupprimerActionPerformed(evt);
            }
        });

        jLabel5.setText("Rechercher : ");

        txtRecherche.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtRechercheActionPerformed(evt);
            }
        });

        tableColis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Identifiant", "Nom", "Poids", "Type", "Client"
            }
        ));
        jScrollPane1.setViewportView(tableColis);

        comboClient.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sélectionner un client" }));
        comboClient.setName(""); // NOI18N
        comboClient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboClientActionPerformed(evt);
            }
        });

        comboType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sélectionner un type" }));
        comboType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboTypeActionPerformed(evt);
            }
        });

        txtNom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNomActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(comboClient, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(comboType, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(spinnerPoids)
                            .addComponent(txtNom)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnEnregistrer)
                        .addGap(33, 33, 33)
                        .addComponent(btnModifier)
                        .addGap(29, 29, 29)
                        .addComponent(btnSupprimer)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(txtRecherche, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtRecherche, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtNom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(spinnerPoids, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(comboType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(comboClient, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addGap(54, 54, 54)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnEnregistrer)
                            .addComponent(btnModifier)
                            .addComponent(btnSupprimer))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 23, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(36, 36, 36))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void comboClientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboClientActionPerformed
        // TODO add your handling code here:
        checkFields();
    }//GEN-LAST:event_comboClientActionPerformed

    private void txtNomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNomActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNomActionPerformed

    private void comboTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboTypeActionPerformed
        // TODO add your handling code here:
        checkFields();
    }//GEN-LAST:event_comboTypeActionPerformed

    private void btnEnregistrerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnregistrerActionPerformed
        // TODO add your handling code here:
        // Désactiver le bouton pendant l'opération
        btnEnregistrer.setEnabled(false);
        
        try {
            int typeId = getSelectedTypeId();
            int clientId = getSelectedClientId();
            
            if (typeId == -1 || clientId == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Veuillez sélectionner un type et un client valides", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                btnEnregistrer.setEnabled(true);
                return;
            }
            
            String query = "INSERT INTO colis (Nom_colis, Poids_colis, Id_type, Id_client) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, txtNom.getText().trim());
            stmt.setDouble(2, (Double) spinnerPoids.getValue());
            stmt.setInt(3, typeId);
            stmt.setInt(4, clientId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Colis enregistré avec succès!", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadColis(); // Recharger la table
                clearFields();
                disableButtons();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de l'enregistrement du colis", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                btnEnregistrer.setEnabled(true);
            }
            
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'enregistrement du colis", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de l'enregistrement: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            btnEnregistrer.setEnabled(true);
        }
    }//GEN-LAST:event_btnEnregistrerActionPerformed

    private void btnModifierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModifierActionPerformed
        // TODO add your handling code here:
         if (selectedColisId == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un colis à modifier", 
                "Avertissement", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Désactiver le bouton pendant l'opération
        btnModifier.setEnabled(false);
        
        try {
            int typeId = getSelectedTypeId();
            int clientId = getSelectedClientId();
            
            if (typeId == -1 || clientId == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Veuillez sélectionner un type et un client valides", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                btnModifier.setEnabled(true);
                return;
            }
            
            String query = "UPDATE colis SET Nom_colis = ?, Poids_colis = ?, Id_type = ?, Id_client = ? WHERE Reference = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, txtNom.getText().trim());
            stmt.setDouble(2, (Double) spinnerPoids.getValue());
            stmt.setInt(3, typeId);
            stmt.setInt(4, clientId);
            stmt.setInt(5, selectedColisId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Colis modifié avec succès!", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadColis(); // Recharger la table
                clearFields();
                disableButtons();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la modification du colis", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                btnModifier.setEnabled(true);
            }
            
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la modification du colis", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de la modification: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            btnModifier.setEnabled(true);
        }
    }//GEN-LAST:event_btnModifierActionPerformed

    private void btnSupprimerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSupprimerActionPerformed
        // TODO add your handling code here:
        if (selectedColisId == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un colis à supprimer", 
                "Avertissement", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirmation = JOptionPane.showConfirmDialog(this, 
            "Êtes-vous sûr de vouloir supprimer ce colis?", 
            "Confirmation de suppression", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirmation == JOptionPane.YES_OPTION) {
            // Désactiver le bouton pendant l'opération
            btnSupprimer.setEnabled(false);
            
            try {
                String query = "DELETE FROM colis WHERE Reference = ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setInt(1, selectedColisId);
                
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Colis supprimé avec succès!", 
                        "Succès", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadColis(); // Recharger la table
                    clearFields();
                    disableButtons();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Erreur lors de la suppression du colis", 
                        "Erreur", 
                        JOptionPane.ERROR_MESSAGE);
                    btnSupprimer.setEnabled(true);
                }
                
                stmt.close();
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Erreur lors de la suppression du colis", e);
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la suppression: " + e.getMessage(),
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                btnSupprimer.setEnabled(true);
            }
        }
    }//GEN-LAST:event_btnSupprimerActionPerformed

    private void txtRechercheActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRechercheActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRechercheActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        MyDarkerLaf.setup();
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        MyDarkerLaf.setup();

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ColisForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEnregistrer;
    private javax.swing.JButton btnModifier;
    private javax.swing.JButton btnSupprimer;
    private javax.swing.JComboBox<String> comboClient;
    private javax.swing.JComboBox<String> comboType;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner spinnerPoids;
    private javax.swing.JTable tableColis;
    private javax.swing.JTextField txtNom;
    private javax.swing.JTextField txtRecherche;
    // End of variables declaration//GEN-END:variables
}