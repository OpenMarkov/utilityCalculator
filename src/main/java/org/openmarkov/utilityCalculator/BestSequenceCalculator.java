/*
 * Copyright 2012 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

import java.awt.Cursor;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import org.openmarkov.core.exception.IncompatibleEvidenceException;
import org.openmarkov.core.exception.InvalidStateException;
import org.openmarkov.core.exception.NotEvaluableNetworkException;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.inference.likelihoodWeighting.LikelihoodWeighting;

public class BestSequenceCalculator {


	private ProbNet probNet;
	private ArrayList<Variable> tunableVariables;
	private Variable utilityVariable;
	private double groundUtility;

	private EvidenceCase currentEvidence;
	private EvidenceCase groundEvidence;
	private LikelihoodWeighting inferenceAlgorithm = null;
	private int neutralStateIndex = -1;
	
	public BestSequenceCalculator(ProbNet probNet,
			ArrayList<Variable> tunableVariables, Variable utilityVariable,
			EvidenceCase currentEvidence, int neutralStateIndex) throws IncompatibleEvidenceException
	{
		this.probNet = probNet;
		this.tunableVariables = tunableVariables;
		this.utilityVariable = utilityVariable;
		this.currentEvidence = currentEvidence;
		this.neutralStateIndex = neutralStateIndex;
		this.groundUtility = Double.NEGATIVE_INFINITY;
		
		init();
	}

	public LikelihoodWeighting getInferenceAlgorithm(ProbNet probNet) 
	{
		if(inferenceAlgorithm == null)
		{
			try {
				inferenceAlgorithm = new LikelihoodWeighting(probNet);
			} catch (NotEvaluableNetworkException e1) {
				e1.printStackTrace();
			}
			inferenceAlgorithm.setSampleSize(2000);			
		}
		return inferenceAlgorithm;
	}

	public Tuning getBestTuning() throws IncompatibleEvidenceException 
	{
		init();
		return getNextTuning();
	}
	
	public List<Tuning> getBestTunings() throws IncompatibleEvidenceException 
	{
		init();
		return getNextTunings();
	}
	
	public Tuning getNextTuning()
	{
		List<Tuning> tuningList = getNextTunings();
		Tuning nextTuning = null;
		if (!tuningList.isEmpty() && tuningList.get(0).getUtility() > 0.0){
			nextTuning = tuningList.get(0);
			applyTuning(nextTuning);
		}
		return nextTuning;
	}	
	
	public List<Tuning> getNextTunings()
	{
		List<Tuning> tuningList = new ArrayList<Tuning>();
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		for (Variable variableToTest : tunableVariables) {
			for (int i = 0; i < variableToTest.getNumStates(); ++i) {
				if (i != neutralStateIndex) {
					EvidenceCase evidence = new EvidenceCase(groundEvidence);
					double utility = Double.NEGATIVE_INFINITY;
					try {
						try {
							evidence.changeFinding(new Finding(variableToTest, i));
						} catch (InvalidStateException e) {
							// Not going to happen
						}
						inferenceAlgorithm.setPostResolutionEvidence(evidence
								.getFindings());
						try {
							utility = inferenceAlgorithm.getProbsAndUtilities()
									.get(utilityVariable).values[0];
						} catch (Exception e) {
							e.printStackTrace();
						}
					} catch (IncompatibleEvidenceException e) {
						utility = Double.NEGATIVE_INFINITY;
					}
					tuningList.add(new Tuning(utility - groundUtility, variableToTest, variableToTest.getStateName(i)));
				}
			}
		}
		Collections.sort(tuningList);
		return tuningList;
	}
	
	public List<Tuning> getBestSequence() throws IncompatibleEvidenceException
	{
		List<Tuning> bestSequence = new ArrayList<Tuning>();

		Tuning bestTuning = getBestTuning();
		do
		{
			bestSequence.add(bestTuning);
			bestTuning = getNextTuning();
		}while(bestTuning != null);			
		return bestSequence;		
	}
	
	public void applyTuning(Tuning tuning) {

		{
			groundUtility += tuning.getUtility();

			try {
				groundEvidence.changeFinding(new Finding(tuning.getVariable(),
						tuning.getVariable().getStateIndex(tuning.getState())));
			} catch (InvalidStateException e) {
				// Not going to happen
				e.printStackTrace();
			} catch (IncompatibleEvidenceException e) {
				// Not going to happen
				e.printStackTrace();
			}
			tunableVariables.remove(tuning.getVariable());
		}
	}
	
	/**
	 * @return the groundUtility
	 */
	public double getGroundUtility() {
		return groundUtility;
	}	
	
	private EvidenceCase getGroundEvidence(EvidenceCase currentEvidence,
			List<Variable> tunableVariables, int neutralStateIndex) {
		EvidenceCase groundEvidence = new EvidenceCase();

		// Calculate ground utility -
		for (Finding finding : currentEvidence.getFindings()) {
			try {
				groundEvidence.addFinding(new Finding(finding.getVariable(),
						finding.getStateIndex()));
			} catch (InvalidStateException e) {
				// Can not happen
				e.printStackTrace();
			} catch (IncompatibleEvidenceException e) {
				// Can not happen
				e.printStackTrace();
			}
		}

		for (Variable tunableVariable : tunableVariables) {
			try {
				if (groundEvidence.contains(tunableVariable)) {
					groundEvidence.changeFinding(new Finding(tunableVariable,
							neutralStateIndex));
				} else {
					groundEvidence.addFinding(new Finding(tunableVariable,
							neutralStateIndex));
				}
			} catch (InvalidStateException e) {
				// Can not happen
				e.printStackTrace();
			} catch (IncompatibleEvidenceException e) {
				// Can not happen
				e.printStackTrace();
			}
		}
		return groundEvidence;
	}
	
	private void init() throws IncompatibleEvidenceException
	{
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		groundEvidence = getGroundEvidence(currentEvidence, tunableVariables, neutralStateIndex);
		groundUtility = Double.NEGATIVE_INFINITY;
		inferenceAlgorithm.setPostResolutionEvidence(groundEvidence.getFindings());
		try {
			groundUtility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
		} catch (IncompatibleEvidenceException e) {
			throw e;
		} catch (Exception e) {
			e.printStackTrace();
		} 				
	}	
}
