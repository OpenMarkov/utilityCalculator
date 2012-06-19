/*
 * Copyright 2011 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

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
import org.openmarkov.utilityCalculator.UtilityCalculator.TuningUtility;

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

        utilityVariablesButtonGroup = new javax.swing.ButtonGroup();
        reportTypeButtonGroup = new javax.swing.ButtonGroup();
        jPanel5 = new javax.swing.JPanel();
        runButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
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
        selectedUtilityVariableRadioButton = new javax.swing.JRadioButton();
        allUtilityVariablesRadioButton = new javax.swing.JRadioButton();
        jPanel3 = new javax.swing.JPanel();
        bestSequenceReportRadioButton = new javax.swing.JRadioButton();
        bestUtilitiesReportRadioButton = new javax.swing.JRadioButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("OpenMarkov - Utility Calculator");

        runButton.setText("Evaluate");
        runButton.setEnabled(false);
        runButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                runButtonActionPerformed(evt);
            }
        });

        cancelButton.setText("Cancel");
        cancelButton.setPreferredSize(new java.awt.Dimension(99, 23));
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelButtonActionPerformed(evt);
            }
        });

        org.jdesktop.layout.GroupLayout jPanel5Layout = new org.jdesktop.layout.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(107, Short.MAX_VALUE)
                .add(runButton)
                .add(18, 18, 18)
                .add(cancelButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 90, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(113, 113, 113))
        );

        jPanel5Layout.linkSize(new java.awt.Component[] {cancelButton, runButton}, org.jdesktop.layout.GroupLayout.HORIZONTAL);

        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel5Layout.createSequentialGroup()
                .addContainerGap(org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(jPanel5Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(cancelButton, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(runButton)))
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
                .add(34, 34, 34)
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jPanel2Layout.createSequentialGroup()
                        .add(tunableVarsScrollPane, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 138, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, 20, Short.MAX_VALUE)
                        .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                            .add(toTunableBtn, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 44, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                            .add(toOtherBtn, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 44, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                        .add(18, 18, 18))
                    .add(jPanel2Layout.createSequentialGroup()
                        .add(jLabel2)
                        .add(123, 123, 123)))
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jLabel3)
                    .add(otherVarsScrollPane, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 148, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(jLabel2)
                    .add(jLabel3))
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel2Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(otherVarsScrollPane, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 206, Short.MAX_VALUE)
                    .add(org.jdesktop.layout.GroupLayout.TRAILING, tunableVarsScrollPane, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 206, Short.MAX_VALUE)
                    .add(jPanel2Layout.createSequentialGroup()
                        .add(toTunableBtn)
                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                        .add(toOtherBtn)
                        .add(0, 154, Short.MAX_VALUE))))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Utility variable"));

        utilityVariableComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        utilityVariableComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                utilityVariableComboBoxActionPerformed(evt);
            }
        });

        utilityVariablesButtonGroup.add(selectedUtilityVariableRadioButton);
        selectedUtilityVariableRadioButton.setSelected(true);
        selectedUtilityVariableRadioButton.setText("Selected variable");
        selectedUtilityVariableRadioButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                selectedUtilityVariableRadioButtonActionPerformed(evt);
            }
        });

        utilityVariablesButtonGroup.add(allUtilityVariablesRadioButton);
        allUtilityVariablesRadioButton.setText("All variables");
        allUtilityVariablesRadioButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                allUtilityVariablesRadioButtonActionPerformed(evt);
            }
        });

        org.jdesktop.layout.GroupLayout jPanel1Layout = new org.jdesktop.layout.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .add(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jPanel1Layout.createSequentialGroup()
                        .add(selectedUtilityVariableRadioButton)
                        .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                        .add(utilityVariableComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, 142, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                    .add(allUtilityVariablesRadioButton))
                .addContainerGap(141, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(org.jdesktop.layout.GroupLayout.TRAILING, jPanel1Layout.createSequentialGroup()
                .add(21, 21, 21)
                .add(allUtilityVariablesRadioButton)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED)
                .add(jPanel1Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(selectedUtilityVariableRadioButton)
                    .add(utilityVariableComboBox, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Report type"));

        reportTypeButtonGroup.add(bestSequenceReportRadioButton);
        bestSequenceReportRadioButton.setSelected(true);
        bestSequenceReportRadioButton.setText("Best sequence");

        reportTypeButtonGroup.add(bestUtilitiesReportRadioButton);
        bestUtilitiesReportRadioButton.setText("Utilities");

        org.jdesktop.layout.GroupLayout jPanel3Layout = new org.jdesktop.layout.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .add(jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(bestSequenceReportRadioButton)
                    .add(bestUtilitiesReportRadioButton))
                .addContainerGap(301, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(jPanel3Layout.createSequentialGroup()
                .add(bestSequenceReportRadioButton)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.RELATED, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .add(bestUtilitiesReportRadioButton))
        );

        org.jdesktop.layout.GroupLayout layout = new org.jdesktop.layout.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(layout.createSequentialGroup()
                .addContainerGap()
                .add(layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(jPanel3, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(jPanel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(jPanel2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(jPanel5, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(org.jdesktop.layout.GroupLayout.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .add(jPanel1, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 107, Short.MAX_VALUE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                .add(jPanel2, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(org.jdesktop.layout.LayoutStyle.UNRELATED)
                .add(jPanel3, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(18, 18, 18)
                .add(jPanel5, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void utilityVariableComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_utilityVariableComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_utilityVariableComboBoxActionPerformed

    private void allUtilityVariablesRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_allUtilityVariablesRadioButtonActionPerformed
        utilityVariableComboBox.setEnabled(false);
    }//GEN-LAST:event_allUtilityVariablesRadioButtonActionPerformed

    private void selectedUtilityVariableRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selectedUtilityVariableRadioButtonActionPerformed
        utilityVariableComboBox.setEnabled(true);
    }//GEN-LAST:event_selectedUtilityVariableRadioButtonActionPerformed

	private void cancelButtonActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_cancelButtonActionPerformed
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
		
		
			UtilityCalculator utilityCalculator = new UtilityCalculator();
			UtilityReport utilityReport = new UtilityReport();
			try {
				if(bestSequenceReportRadioButton.isSelected())
				{
					Variable utilityVariable = null;
					try {
						utilityVariable = net.getVariable(utilityVariableComboBox.getSelectedItem().toString());
					} catch (ProbNodeNotFoundException e) {
						// Can not happen
					}						
					ArrayList<TuningUtility> bestSequence = utilityCalculator.getBestUtilitySequence(net, tunableVariableList, utilityVariable, currentEvidence,  1);
					utilityReport.saveUtility(reportFilename, bestSequence);
				}else
				{
					if(selectedUtilityVariableRadioButton.isSelected())
					{
						Variable utilityVariable = null;
						try {
							utilityVariable = net.getVariable(utilityVariableComboBox.getSelectedItem().toString());
						} catch (ProbNodeNotFoundException e) {
							// Can not happen
						}						
						ArrayList<TuningUtility> tuningUtilities = utilityCalculator.getUtility(net, utilityVariable, tunableVariableList, 1);
						utilityReport.saveUtility(reportFilename, tuningUtilities);
					}else
					{
						ArrayList<TuningUtilities> allTuningUtilities = utilityCalculator.getUtilities(net, tunableVariableList, 1);
						utilityReport.saveAllUtilities(reportFilename, allTuningUtilities);
					}
				}
		        JOptionPane.showMessageDialog(
		                null,
		                "Report has been generated.",
		                "Utility Calculator",
		                JOptionPane.INFORMATION_MESSAGE);
				
			} catch (IOException e) {
		            JOptionPane.showMessageDialog (null,
		                    "Error while trying to generate report",
		                    "Error",
		                    JOptionPane.ERROR_MESSAGE);
					 
					e.printStackTrace();
			}
		
			setVisible(false);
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton allUtilityVariablesRadioButton;
    private javax.swing.JRadioButton bestSequenceReportRadioButton;
    private javax.swing.JRadioButton bestUtilitiesReportRadioButton;
    private static javax.swing.JButton cancelButton;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JList otherVariableList;
    private javax.swing.JScrollPane otherVarsScrollPane;
    private javax.swing.ButtonGroup reportTypeButtonGroup;
    private static javax.swing.JButton runButton;
    private javax.swing.JRadioButton selectedUtilityVariableRadioButton;
    private javax.swing.JButton toOtherBtn;
    private javax.swing.JButton toTunableBtn;
    private javax.swing.JList tunableVariableList;
    private javax.swing.JScrollPane tunableVarsScrollPane;
    private javax.swing.JComboBox utilityVariableComboBox;
    private javax.swing.ButtonGroup utilityVariablesButtonGroup;
    // End of variables declaration//GEN-END:variables
}
