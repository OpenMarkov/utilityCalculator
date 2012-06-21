/*
 * Copyright 2011 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.DefaultTableModel;

import org.openmarkov.core.exception.IncompatibleEvidenceException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.gui.dialog.io.FileFilterXLS;
import org.openmarkov.core.gui.loader.element.OpenMarkovLogoIcon;
import org.openmarkov.core.gui.localize.StringResource;
import org.openmarkov.core.gui.localize.StringResourceLoader;
import org.openmarkov.core.gui.plugin.ToolPlugin;
import org.openmarkov.core.gui.window.MainPanel;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.utilityCalculator.UtilityCalculator.TuningUtilities;

/**
 * GUI for the utility calculator
 * 
 * @author fjdiez
 * @author ibermejo
 * @version 1.0
 * @since OpenMarkov 1.0
 */

@SuppressWarnings("serial")
@ToolPlugin(name = "UtilityCalculator", command = "Tools.UtilityCalculator")
public class UtilityCalculatorGUI extends javax.swing.JDialog {

	private ProbNet net;
	private EvidenceCase currentEvidence;
	private ArrayList<TuningUtilities> allTuningUtilities;
	private List<Tuning> bestSequence;
	private List<Tuning> nextTunings;
	private BestSequenceCalculator bestSequenceCalculator;
	/**
	 * Messages string resource.
	 */
	private StringResource stringResource;
	private StringResource utilityStringResource;
	private Vector<String> otherVariables = null;
	private Vector<String> tunableVariables = null;
	private JFileChooser reportFileChooser = null;

	/**
	 * Constructor for UtilityCalculatorGUI.
	 * 
	 * @param parent
	 */
	public UtilityCalculatorGUI(JFrame parent) {
		super(parent, true);
		stringResource = StringResourceLoader.getUniqueInstance()
				.getBundleMessages();
		utilityStringResource = StringResourceLoader.getUniqueInstance()
				.getBundle("UtilityCalculator");
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			initComponents();
			setIconImage(OpenMarkovLogoIcon.getUniqueInstance()
					.getOpenMarkovLogoIconImage16());
		} catch (ClassNotFoundException ex) {
			Logger.getLogger(UtilityCalculatorGUI.class.getName()).log(
					Level.SEVERE, null, ex);
		} catch (InstantiationException ex) {
			Logger.getLogger(UtilityCalculatorGUI.class.getName()).log(
					Level.SEVERE, null, ex);
		} catch (IllegalAccessException ex) {
			Logger.getLogger(UtilityCalculatorGUI.class.getName()).log(
					Level.SEVERE, null, ex);
		} catch (UnsupportedLookAndFeelException ex) {
			Logger.getLogger(UtilityCalculatorGUI.class.getName()).log(
					Level.SEVERE, null, ex);
		}
		setDefaultCloseOperation(HIDE_ON_CLOSE);
		setLocationRelativeTo(null);
		
		DefaultTableModel tuningSequenceTableModel = new TuningTableModel();
		tuningSequenceTable.setModel(tuningSequenceTableModel);
		tuningSequenceTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		DefaultTableModel nextTuningTableModel = new TuningTableModel();
		nextTuningTable.setModel(nextTuningTableModel);
		nextTuningTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		nextTuningTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				super.mouseClicked(e);
				if(e.getClickCount()>1)
				{
					applySelectedTuning();
				}
			}
			
		});
		
		if(MainPanel.getUniqueInstance().getMainPanelListenerAssistant()
				.getCurrentNetworkPanel()!= null)
		{
			net = MainPanel.getUniqueInstance().getMainPanelListenerAssistant()
					.getCurrentNetworkPanel().getProbNet();
			currentEvidence = MainPanel.getUniqueInstance().getMainPanelListenerAssistant()
					.getCurrentNetworkPanel().getEditorPanel().getCurrentEvidenceCase();
			
			otherVariables = new Vector<String>();
			tunableVariables = new Vector<String>();
			for(ProbNode probNode: net.getProbNodes())
			{
				if(probNode.getNodeType() != NodeType.UTILITY)
				{
					if (probNode.additionalProperties.get("tunable") != null){
						tunableVariables.add(probNode.getName());
					}else
					{
						otherVariables.add(probNode.getName());
					}
				}
			}
			Collections.sort(otherVariables);
			Collections.sort(tunableVariables);
			otherVariableList.setListData(otherVariables);
			tunableVariableList.setListData(tunableVariables);
			runButton.setEnabled(!tunableVariables.isEmpty());
			
			utilityVariableComboBox.removeAllItems();
			for(ProbNode probNode: net.getProbNodes())
			{
				if(probNode.getNodeType() == NodeType.UTILITY)
				{
					utilityVariableComboBox.addItem(probNode.getName());
					if(probNode.additionalProperties.get("targetUtility") != null)
					{
						utilityVariableComboBox.setSelectedItem(probNode.getName());
					}
				}
			}	
			
			setVisible(true);
		}else
		{
			JOptionPane.showMessageDialog (null,
                    "Open a net first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);			
		}//TODO fail if the open net has no utility nodes
	}

	/**
	 * This method is called from within the constructor to initialize the form.
	 * WARNING: Do NOT modify this code. The content of this method is always
	 * regenerated by the Form Editor.
	 */
	// <editor-fold defaultstate="collapsed" desc="Generated Code">
	// <editor-fold defaultstate="collapsed"
	// <editor-fold defaultstate="collapsed"
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        searchTypeButtonGroup = new javax.swing.ButtonGroup();
        jPanel5 = new javax.swing.JPanel();
        runButton = new javax.swing.JButton();
        closeButton = new javax.swing.JButton();
        saveReportButton = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        tunableVarsScrollPane = new javax.swing.JScrollPane();
        tunableVariableList = new javax.swing.JList();
        otherVarsScrollPane = new javax.swing.JScrollPane();
        otherVariableList = new javax.swing.JList();
        toTunableBtn = new javax.swing.JButton();
        toOtherBtn = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        utilityVariableComboBox = new javax.swing.JComboBox();
        jPanel3 = new javax.swing.JPanel();
        automaticSearchRadioButton = new javax.swing.JRadioButton();
        steppedSearchRadioButton = new javax.swing.JRadioButton();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tuningSequenceTable = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        lblTotalUtility = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        nextTuningTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("OpenMarkov - Utility Calculator");
        setPreferredSize(new java.awt.Dimension(465, 750));

        runButton.setText("Run");
        runButton.setEnabled(false);
        runButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                runButtonActionPerformed(evt);
            }
        });

        closeButton.setText("Close");
        closeButton.setPreferredSize(new java.awt.Dimension(99, 23));
        closeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                closeButtonActionPerformed(evt);
            }
        });

        saveReportButton.setEnabled(false);
        saveReportButton.setLabel("Save Report");
        saveReportButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveReportButtonActionPerformed(evt);
            }
        });

        org.jdesktop.layout.GroupLayout jPanel5Layout = new org.jdesktop.layout.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel5Layout.createSequentialGroup()
                .add(79, 79, 79)
                .add(runButton)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                .add(saveReportButton)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                .add(closeButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 90, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel5Layout.linkSize(new java.awt.Component[] {closeButton, runButton}, org.jdesktop.layout.GroupLayout.HORIZONTAL);

        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(runButton)
                    .add(closeButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(saveReportButton))
                .addContainerGap())
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Variables"));

        tunableVariableList.setModel(new javax.swing.AbstractListModel() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public Object getElementAt(int i) { return strings[i]; }
        });
        tunableVarsScrollPane.setViewportView(tunableVariableList);

        otherVariableList.setModel(new javax.swing.AbstractListModel() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public Object getElementAt(int i) { return strings[i]; }
        });
        otherVarsScrollPane.setViewportView(otherVariableList);

        toTunableBtn.setText("<-");
        toTunableBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toTunableBtnActionPerformed(evt);
            }
        });

        toOtherBtn.setText("->");
        toOtherBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toOtherBtnActionPerformed(evt);
            }
        });

        jLabel2.setText("Tunable Variables:");

        jLabel3.setText("Other Variables:");

        org.jdesktop.layout.GroupLayout jPanel2Layout = new org.jdesktop.layout.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jPanel2Layout.createSequentialGroup()
                        .add(jLabel2)
                        .add(0, 0, Short.MAX_VALUE))
                    .add(jPanel2Layout.createSequentialGroup()
                        .add(tunableVarsScrollPane)
                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                        .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                            .add(toTunableBtn, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 44, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                            .add(toOtherBtn, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 44, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel2Layout.createSequentialGroup()
                        .add(jLabel3)
                        .add(94, 94, 94))
                    .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel2Layout.createSequentialGroup()
                        .add(otherVarsScrollPane, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 179, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel2Layout.createSequentialGroup()
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(jLabel2)
                    .add(jLabel3))
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING, false)
                    .add(jPanel2Layout.createSequentialGroup()
                        .add(toTunableBtn)
                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                        .add(toOtherBtn))
                    .add(tunableVarsScrollPane, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 122, Short.MAX_VALUE)
                    .add(otherVarsScrollPane, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .add(53, 53, 53))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Utility variable"));

        utilityVariableComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        utilityVariableComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                utilityVariableComboBoxActionPerformed(evt);
            }
        });

        org.jdesktop.layout.GroupLayout jPanel1Layout = new org.jdesktop.layout.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .add(utilityVariableComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 162, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel1Layout.createSequentialGroup()
                .add(0, 0, Short.MAX_VALUE)
                .add(utilityVariableComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Search type"));

        searchTypeButtonGroup.add(automaticSearchRadioButton);
        automaticSearchRadioButton.setSelected(true);
        automaticSearchRadioButton.setText("Automatic");

        searchTypeButtonGroup.add(steppedSearchRadioButton);
        steppedSearchRadioButton.setLabel("Step-by-step");

        org.jdesktop.layout.GroupLayout jPanel3Layout = new org.jdesktop.layout.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .add(automaticSearchRadioButton)
                .add(18, 18, 18)
                .add(steppedSearchRadioButton)
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                .add(automaticSearchRadioButton)
                .add(steppedSearchRadioButton))
        );

        steppedSearchRadioButton.getAccessibleContext().setAccessibleName("SetByStep");

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("Tuning sequence"));

        tuningSequenceTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tuningSequenceTable);

        jLabel1.setText("Total utility:");

        org.jdesktop.layout.GroupLayout jPanel4Layout = new org.jdesktop.layout.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .add(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jScrollPane2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 413, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(jPanel4Layout.createSequentialGroup()
                        .add(jLabel1)
                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                        .add(lblTotalUtility)))
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel4Layout.createSequentialGroup()
                .add(jScrollPane2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 128, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                .add(jPanel4Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(jLabel1)
                    .add(lblTotalUtility))
                .add(0, 11, Short.MAX_VALUE))
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder("Next tuning"));

        nextTuningTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(nextTuningTable);

        org.jdesktop.layout.GroupLayout jPanel6Layout = new org.jdesktop.layout.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel6Layout.createSequentialGroup()
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(jScrollPane3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 413, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jScrollPane3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 128, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
        );

        org.jdesktop.layout.GroupLayout layout = new org.jdesktop.layout.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(layout.createSequentialGroup()
                .addContainerGap()
                .add(layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jPanel3, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(layout.createSequentialGroup()
                        .add(jPanel6, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                        .add(0, 0, Short.MAX_VALUE))
                    .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel5, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(org.jdesktop.layout.GroupLayout.TRAILING, layout.createSequentialGroup()
                        .add(0, 0, Short.MAX_VALUE)
                        .add(jPanel4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                    .add(jPanel2, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(jPanel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(org.jdesktop.layout.GroupLayout.TRAILING, layout.createSequentialGroup()
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(jPanel1, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 171, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel4, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel6, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel5, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(118, 118, 118))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void utilityVariableComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_utilityVariableComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_utilityVariableComboBoxActionPerformed

    private void saveReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveReportButtonActionPerformed
		reportFileChooser = new JFileChooser();
		reportFileChooser.setAcceptAllFileFilterUsed(false);
		reportFileChooser.setFileFilter(new FileFilterXLS());

		if(reportFileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
		{
			String reportFilename = reportFileChooser.getSelectedFile().getAbsolutePath();
			if(!reportFilename.endsWith(".xls"))
			{
				reportFilename +=".xls";
			}
			try
			{
				UtilityReport utilityReport = new UtilityReport();
				utilityReport.saveTuningList(reportFilename, bestSequence);
			} catch (IOException e) {
		            JOptionPane.showMessageDialog (null,
		                    "Error while trying to generate report",
		                    "Error",
		                    JOptionPane.ERROR_MESSAGE);
					 
					e.printStackTrace();
			}			
		}
				
	}//GEN-LAST:event_saveReportButtonActionPerformed

	private void closeButtonActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_cancelButtonActionPerformed
		this.setVisible(false);
	}// GEN-LAST:event_cancelButtonActionPerformed

	private void runButtonActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_EvaluateButtonActionPerformed
		ArrayList<Variable> tunableVariableList = new ArrayList<Variable>();
		for(String variableName : tunableVariables)
		{
			try {
				Variable tunableVariable = net.getVariable(variableName);
				tunableVariableList.add(tunableVariable);
				net.getProbNode(variableName).additionalProperties.put("tunable", "true");
				
			} catch (ProbNodeNotFoundException e) {
				// Can not happen
			}
		}
		for(String variableName : otherVariables)
		{
			try {
				net.getProbNode(variableName).additionalProperties.remove("tunable");
			} catch (ProbNodeNotFoundException e) {
				// Can not happen
			}
		}
		for(int i= 0; i < utilityVariableComboBox.getItemCount(); ++i)
		{
			String variableName = utilityVariableComboBox.getItemAt(i).toString();
			try {
				if(i == utilityVariableComboBox.getSelectedIndex())
				{
					net.getProbNode(variableName).additionalProperties.put("targetUtility", "true");
				}else
				{
					net.getProbNode(variableName).additionalProperties.remove("targetUtility");
				}
			} catch (ProbNodeNotFoundException e) {
				// Can not happen
			}
		}
		
		Variable utilityVariable = null;
		try {
			utilityVariable = net.getVariable(utilityVariableComboBox.getSelectedItem().toString());
		} catch (ProbNodeNotFoundException e) {
			// Can not happen
		}						

		//Clean tuning sequence table
		DefaultTableModel tuningSequenceTableModel = (DefaultTableModel)tuningSequenceTable.getModel();
		tuningSequenceTableModel.setRowCount(0);

		//Clean next tunings table
		DefaultTableModel nextTuningTableModel = (DefaultTableModel)nextTuningTable.getModel();
		nextTuningTableModel.setRowCount(0);
		
		try {
			bestSequenceCalculator = new BestSequenceCalculator(net, tunableVariableList, utilityVariable, currentEvidence, 1);
			DecimalFormat df = new DecimalFormat("#.##");
			lblTotalUtility.setText(df.format(bestSequenceCalculator.getGroundUtility()));	
			if(automaticSearchRadioButton.isSelected())
			{
				BestSequenceSearchTask bestSequenceSearchTask = new BestSequenceSearchTask(bestSequenceCalculator);
				bestSequenceSearchTask.execute();
				
			}else
			{
				NextTuningsSearchTask nextTuningsSearchTask = new NextTuningsSearchTask(bestSequenceCalculator);
				nextTuningsSearchTask.execute();
			}
		} catch (IncompatibleEvidenceException e) {
			JOptionPane.showMessageDialog (null,
                    "Ground evidence is incompatible with current evidence",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);			
		}	

		
        
	}// GEN-LAST:event_EvaluateButtonActionPerformed

	private void toTunableBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton1ActionPerformed
		for (Object variable : otherVariableList.getSelectedValues()) {
			otherVariables.remove(variable);
			tunableVariables.add((String) variable);
		}
		Collections.sort(otherVariables);
		Collections.sort(tunableVariables);
		
		otherVariableList.setListData(otherVariables);
		tunableVariableList.setListData(tunableVariables);
		runButton.setEnabled(!tunableVariables.isEmpty());
	}// GEN-LAST:event_jButton1ActionPerformed

	private void toOtherBtnActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton3ActionPerformed
		for (Object variable : tunableVariableList.getSelectedValues()) {
			tunableVariables.remove(variable);
			otherVariables.add((String) variable);
		}
		Collections.sort(otherVariables);
		Collections.sort(tunableVariables);

		otherVariableList.setListData(otherVariables);
		tunableVariableList.setListData(tunableVariables);
		runButton.setEnabled(!tunableVariables.isEmpty());
	}// GEN-LAST:event_jButton3ActionPerformed

	private void applySelectedTuning() {
		Tuning selectedTuning = nextTunings.get(nextTuningTable.getSelectedRow());
		bestSequenceCalculator.applyTuning(selectedTuning);
		
		DefaultTableModel tableModel = (DefaultTableModel)tuningSequenceTable.getModel();
 	    DecimalFormat df = new DecimalFormat("#.##");
		tableModel.addRow(new Object[] {
				selectedTuning.getVariable().getName(),
				selectedTuning.getState(),
				df.format(selectedTuning.getUtility()) });
		lblTotalUtility.setText(df.format(bestSequenceCalculator.getGroundUtility()));			
		
		NextTuningsSearchTask nextTuningsSearchTask = new NextTuningsSearchTask(bestSequenceCalculator);
		nextTuningsSearchTask.execute();
		((DefaultTableModel)nextTuningTable.getModel()).setRowCount(0);
	}	
	
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton automaticSearchRadioButton;
    private static javax.swing.JButton closeButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblTotalUtility;
    private javax.swing.JTable nextTuningTable;
    private javax.swing.JList otherVariableList;
    private javax.swing.JScrollPane otherVarsScrollPane;
    private static javax.swing.JButton runButton;
    private javax.swing.JButton saveReportButton;
    private javax.swing.ButtonGroup searchTypeButtonGroup;
    private javax.swing.JRadioButton steppedSearchRadioButton;
    private javax.swing.JButton toOtherBtn;
    private javax.swing.JButton toTunableBtn;
    private javax.swing.JList tunableVariableList;
    private javax.swing.JScrollPane tunableVarsScrollPane;
    private javax.swing.JTable tuningSequenceTable;
    private javax.swing.JComboBox utilityVariableComboBox;
    // End of variables declaration//GEN-END:variables
    
	private class TuningTableModel extends DefaultTableModel {
		public TuningTableModel() {
			super(new String[] {"Variable", "State", "Utility"}, 0);
		}

		@Override
		public boolean isCellEditable(int arg0, int arg1) {
			return false;
		}
	}    
	
	private class BestSequenceSearchTask extends SwingWorker<List<Tuning>, Tuning>
	{
		private BestSequenceCalculator bestSequenceCalculator;

		/**
		 * Constructor for BestSequenceSearchTask
		 * @param bestSequenceCalculator
		 */
		public BestSequenceSearchTask(BestSequenceCalculator bestSequenceCalculator) {
			this.bestSequenceCalculator = bestSequenceCalculator;
		}

		@Override
		protected List<Tuning> doInBackground() throws Exception {
			List<Tuning> bestSequence = new ArrayList<Tuning>();

			runButton.setEnabled(false);
			closeButton.setEnabled(false);
			saveReportButton.setEnabled(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
			Tuning bestTuning = bestSequenceCalculator.getBestTuning();
			do
			{
				publish(bestTuning);
				bestSequence.add(bestTuning);
				bestTuning = bestSequenceCalculator.getNextTuning();
			}while(bestTuning != null);			
			return bestSequence;
		}


		@Override
		protected void done() {
			setCursor(Cursor.getDefaultCursor());
			runButton.setEnabled(true);
			saveReportButton.setEnabled(true);
			closeButton.setEnabled(true);
			
			try {
				bestSequence = get();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (ExecutionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
	        JOptionPane.showMessageDialog(
	                null,
	                "The search has finished.",
	                "Utility Calculator",
	                JOptionPane.INFORMATION_MESSAGE);	
		}

		@Override
		protected void process(List<Tuning> chunks) {
			super.process(chunks);
			DefaultTableModel tableModel = (DefaultTableModel)tuningSequenceTable.getModel();
     	    DecimalFormat df = new DecimalFormat("#.##");
			
			for(Tuning bestTuning : chunks)
			{
				Object[] row = new Object[] {bestTuning.getVariable().getName(), bestTuning.getState(), df.format(bestTuning.getUtility())};
				tableModel.addRow(row);
			}
			lblTotalUtility.setText(df.format(bestSequenceCalculator.getGroundUtility()));			
		}
		
	}
	
	private class NextTuningsSearchTask extends SwingWorker<List<Tuning>, Tuning>
	{
		private BestSequenceCalculator bestSequenceCalculator;
		
		public NextTuningsSearchTask(BestSequenceCalculator bestSequenceCalculator) {
			this.bestSequenceCalculator = bestSequenceCalculator;
		}



		@Override
		protected List<Tuning> doInBackground() throws Exception {
			
			setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
			runButton.setEnabled(false);
			closeButton.setEnabled(false);
			saveReportButton.setEnabled(false);
			
			List<Tuning> nextTunings = bestSequenceCalculator.getNextTunings();
			for(Tuning tuning : nextTunings)
			{
				publish(tuning);
			}			
			return nextTunings;
		}


		@Override
		protected void done() {
			setCursor(Cursor.getDefaultCursor());
			runButton.setEnabled(true);
			saveReportButton.setEnabled(true);
			closeButton.setEnabled(true);
			
			try {
				nextTunings = get();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (ExecutionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		@Override
		protected void process(List<Tuning> chunks) {
			super.process(chunks);
			DefaultTableModel tableModel = (DefaultTableModel)nextTuningTable.getModel();
     	    DecimalFormat df = new DecimalFormat("#.##");
			
			for(Tuning bestTuning : chunks)
			{
				Object[] row = new Object[] {bestTuning.getVariable().getName(), bestTuning.getState(), df.format(bestTuning.getUtility())};
				tableModel.addRow(row);
			}
		}
		
	}	
	
}


