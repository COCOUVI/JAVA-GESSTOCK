/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gestion_stock;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.program.properties.MyDarkerLaf;

/**
 *
 * @author Daniel Yann QUENUM
 */
public class ClientForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ClientForm.class.getName());
    
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private Connection connection;
    private int selectedClientId = -1;
    private final Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    /**
     * Creates new form ClientForm
     */
    public ClientForm() {
        initComponents();
        this.setLocationRelativeTo(null);
        initializeComponents();
        connectToDatabase();
        loadClients();
        disableButtons();
    }
    
    
     private void initializeComponents() {
        // Initialiser le modèle de table
        tableModel = (DefaultTableModel) jTable1.getModel();
        sorter = new TableRowSorter<>(tableModel);
        jTable1.setRowSorter(sorter);
        
        // Ajouter le listener pour la sélection de ligne
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectClientFromTable();
            }
        });
        
        // Validation d'email avec caretUpdate
        email.addCaretListener(new CaretListener() {
            @Override
            public void caretUpdate(CaretEvent e) {
                validateEmail();
                checkFields();
            }
        });
        
        // Désactiver le pavé alphabétique pour le téléphone
        telephone.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != '+' && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    evt.consume();
                }
            }
        });
        
        // Ajouter le listener pour la recherche dynamique
        rechercher.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }
            
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }
            
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }
        });
        
        // Ajouter les listeners pour les champs de texte
        javax.swing.event.DocumentListener fieldListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                checkFields();
            }
            
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                checkFields();
            }
            
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                checkFields();
            }
        };
        
        nom.getDocument().addDocumentListener(fieldListener);
        telephone.getDocument().addDocumentListener(fieldListener);
    }
    
    private void validateEmail() {
        String emailText = email.getText().trim();
        if (!emailText.isEmpty()) {
            if (emailPattern.matcher(emailText).matches()) {
                email.setBackground(java.awt.Color.WHITE);
            } else {
                email.setBackground(java.awt.Color.PINK);
            }
        } else {
            email.setBackground(java.awt.Color.WHITE);
        }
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
    
    private void loadClients() {
        try {
            tableModel.setRowCount(0); // Vider la table
            
            String query = "SELECT * FROM client";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("Id_client"),
                    rs.getString("Nom_prenom"),
                    rs.getString("Email_client"),
                    rs.getString("Numero_tel")
                };
                tableModel.addRow(row);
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
    
    private void filterTable() {
        String text = rechercher.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }
    
    private void checkFields() {
        String emailText = email.getText().trim();
        boolean emailValid = emailText.isEmpty() || emailPattern.matcher(emailText).matches();
        
        boolean allFieldsFilled = !nom.getText().trim().isEmpty() &&
                                 !emailText.isEmpty() &&
                                 !telephone.getText().trim().isEmpty() &&
                                 emailValid;
        
        enregistrer.setEnabled(allFieldsFilled && selectedClientId == -1);
    }
    
    private void disableButtons() {
        enregistrer.setEnabled(false);
        modifer.setEnabled(false);
        Supprimer.setEnabled(false);
    }
    
    private void clearFields() {
        nom.setText("");
        email.setText("");
        telephone.setText("");
        selectedClientId = -1;
        email.setBackground(java.awt.Color.WHITE);
    }
    
    private void selectClientFromTable() {
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = jTable1.convertRowIndexToModel(selectedRow);
            selectedClientId = (int) tableModel.getValueAt(modelRow, 0);
            nom.setText(tableModel.getValueAt(modelRow, 1).toString());
            email.setText(tableModel.getValueAt(modelRow, 2).toString());
            telephone.setText(tableModel.getValueAt(modelRow, 3).toString());
            
            // Activer les boutons Modifier et Supprimer
            modifer.setEnabled(true);
            Supprimer.setEnabled(true);
            enregistrer.setEnabled(false);
            
            validateEmail(); // Valider l'email après remplissage
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        rechercher = new javax.swing.JTextField();
        enregistrer = new javax.swing.JButton();
        modifer = new javax.swing.JButton();
        Supprimer = new javax.swing.JButton();
        nom = new javax.swing.JTextField();
        email = new javax.swing.JTextField();
        telephone = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Tempus Sans ITC", 1, 24)); // NOI18N
        jLabel1.setText("GESTION DES CLIENTS");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Nom :");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Email : ");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Téléphone :");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Identifiant", "Nom", "Email", "Téléphone"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Rechercher : ");

        enregistrer.setText("Enregistrer");
        enregistrer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                enregistrerActionPerformed(evt);
            }
        });

        modifer.setText("Modifier");
        modifer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modiferActionPerformed(evt);
            }
        });

        Supprimer.setText("Supprimer");
        Supprimer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SupprimerActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(enregistrer)
                                .addGap(53, 53, 53)
                                .addComponent(modifer)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 59, Short.MAX_VALUE)
                                .addComponent(Supprimer))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING))
                                .addGap(41, 41, 41)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(nom, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                                    .addComponent(email)
                                    .addComponent(telephone))))))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(99, 99, 99)
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(rechercher))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 100, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 452, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(38, 38, 38))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(31, 31, 31))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(rechercher, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(nom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addGap(32, 32, 32)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(email, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(35, 35, 35)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(telephone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addGap(56, 56, 56)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(enregistrer)
                            .addComponent(modifer)
                            .addComponent(Supprimer)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(45, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void enregistrerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_enregistrerActionPerformed
        // TODO add your handling code here:
        // Désactiver le bouton pendant l'opération
        enregistrer.setEnabled(false);
        
        // Valider l'email avant enregistrement
        String emailText = email.getText().trim();
        if (!emailPattern.matcher(emailText).matches()) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez entrer une adresse email valide", 
                "Email invalide", 
                JOptionPane.WARNING_MESSAGE);
            enregistrer.setEnabled(true);
            return;
        }
        
        try {
            String query = "INSERT INTO client (Nom_prenom, Email_client, Numero_tel) VALUES (?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, nom.getText().trim());
            stmt.setString(2, emailText);
            stmt.setString(3, telephone.getText().trim());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Client enregistré avec succès!", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadClients(); // Recharger la table
                clearFields();
                disableButtons();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de l'enregistrement du client", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                enregistrer.setEnabled(true);
            }
            
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'enregistrement du client", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de l'enregistrement: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            enregistrer.setEnabled(true);
        }
    }//GEN-LAST:event_enregistrerActionPerformed

    private void modiferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modiferActionPerformed
        // TODO add your handling code here:
        if (selectedClientId == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un client à modifier", 
                "Avertissement", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Valider l'email avant modification
        String emailText = email.getText().trim();
        if (!emailPattern.matcher(emailText).matches()) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez entrer une adresse email valide", 
                "Email invalide", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Désactiver le bouton pendant l'opération
        modifer.setEnabled(false);
        
        try {
            String query = "UPDATE client SET Nom_prenom = ?, Email_client = ?, Numero_tel = ? WHERE Id_client = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, nom.getText().trim());
            stmt.setString(2, emailText);
            stmt.setString(3, telephone.getText().trim());
            stmt.setInt(4, selectedClientId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Client modifié avec succès!", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadClients(); // Recharger la table
                clearFields();
                disableButtons();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la modification du client", 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                modifer.setEnabled(true);
            }
            
            stmt.close();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de la modification du client", e);
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de la modification: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            modifer.setEnabled(true);
        }
    }//GEN-LAST:event_modiferActionPerformed

    private void SupprimerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SupprimerActionPerformed
        // TODO add your handling code here:
        if (selectedClientId == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un client à supprimer", 
                "Avertissement", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirmation = JOptionPane.showConfirmDialog(this, 
            "Êtes-vous sûr de vouloir supprimer ce client?", 
            "Confirmation de suppression", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirmation == JOptionPane.YES_OPTION) {
            // Désactiver le bouton pendant l'opération
            Supprimer.setEnabled(false);
            
            try {
                String query = "DELETE FROM client WHERE Id_client = ?";
                PreparedStatement stmt = connection.prepareStatement(query);
                stmt.setInt(1, selectedClientId);
                
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Client supprimé avec succès!", 
                        "Succès", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadClients(); // Recharger la table
                    clearFields();
                    disableButtons();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Erreur lors de la suppression du client", 
                        "Erreur", 
                        JOptionPane.ERROR_MESSAGE);
                    Supprimer.setEnabled(true);
                }
                
                stmt.close();
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Erreur lors de la suppression du client", e);
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la suppression: " + e.getMessage(),
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
                Supprimer.setEnabled(true);
            }
        }
    }//GEN-LAST:event_SupprimerActionPerformed

    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        MyDarkerLaf.setup();
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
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
        //</editor-fold>
        MyDarkerLaf.setup();
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ClientForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Supprimer;
    private javax.swing.JTextField email;
    private javax.swing.JButton enregistrer;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JButton modifer;
    private javax.swing.JTextField nom;
    private javax.swing.JTextField rechercher;
    private javax.swing.JTextField telephone;
    // End of variables declaration//GEN-END:variables
}
