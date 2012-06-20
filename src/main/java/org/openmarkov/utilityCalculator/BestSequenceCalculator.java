/*
 * Copyright 2012 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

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
			EvidenceCase currentEvidence, int neutralStateIndex)
	{
		this.probNet = probNet;
		this.tunableVariables = tunableVariables;
		this.utilityVariable = utilityVariable;
		this.currentEvidence = currentEvidence;
		this.neutralStateIndex = neutralStateIndex;
	}

	public LikelihoodWeighting getInferenceAlgorithm(ProbNet probNet) {
		if(inferenceAlgorithm == null)
		{
			try {
				inferenceAlgorithm = new LikelihoodWeighting(probNet);
			} catch (NotEvaluableNetworkException e1) {
				e1.printStackTrace();
			}
			inferenceAlgorithm.setSampleSize(1000);			
		}
		return inferenceAlgorithm;
	}
	
	
	public Tuning getBestTuning()	{
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		groundEvidence = getGroundEvidence(currentEvidence, tunableVariables, neutralStateIndex);
		groundUtility = 0.0;
		inferenceAlgorithm.setPostResolutionEvidence(groundEvidence.getFindings());
		try {
			groundUtility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
		} catch (Exception e) {
			e.printStackTrace();
		} 		
		
		return getNext();
	}
	
	public Tuning getNext()
	{
		Tuning bestTuning = null;
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		double bestInterventionUtility = groundUtility;
		Variable bestVariableToTune = null;
		int bestStateIndex = -1;
		for(Variable variableToTest : tunableVariables)
		{
			for(int i= 0; i < variableToTest.getNumStates(); ++i)
			{
				if(i != neutralStateIndex)
				{
					EvidenceCase evidence = new EvidenceCase(groundEvidence);
					double utility = Double.NEGATIVE_INFINITY;
					try {
						try {
							evidence.changeFinding(new Finding(variableToTest, i));
						} catch (InvalidStateException e) {
							// Not going to happen
						}
						inferenceAlgorithm.setPostResolutionEvidence(evidence.getFindings());
						try {
							utility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
						} catch (Exception e) {
							e.printStackTrace();
						} 
					} catch (IncompatibleEvidenceException e) {
						utility = Double.NEGATIVE_INFINITY;
					}
					if(utility > bestInterventionUtility)
					{
						bestInterventionUtility = utility;
						bestVariableToTune  = variableToTest;
						bestStateIndex = i;
					}
				}
			}
		}
		if(bestVariableToTune != null)
		{
			bestTuning = new Tuning(bestInterventionUtility - groundUtility,
					bestVariableToTune, bestVariableToTune
							.getStateName(bestStateIndex));
			groundUtility = bestInterventionUtility;
			
			try {
				groundEvidence.changeFinding(new Finding(bestVariableToTune, bestStateIndex));
			} catch (InvalidStateException e) {
				// Not going to happen
				e.printStackTrace();
			} catch (IncompatibleEvidenceException e) {
				// Not going to happen
				e.printStackTrace();
			}
			tunableVariables.remove(bestVariableToTune);
		}
		return bestTuning;
	}	
	
	private EvidenceCase getGroundEvidence(EvidenceCase currentEvidence, ArrayList<Variable> tunableVariables, int neutralStateIndex) {
		EvidenceCase groundEvidence = new EvidenceCase();
		
		// Calculate ground utility - 
		for(Finding finding : currentEvidence.getFindings())
		{
			try {
				groundEvidence.addFinding(new Finding(finding.getVariable(), finding.getStateIndex()));
			} catch (InvalidStateException e) {
				// Can not happen
				e.printStackTrace();
			} catch (IncompatibleEvidenceException e) {
				// Can not happen
				e.printStackTrace();
			}
		}

		for(Variable tunableVariable : tunableVariables)
		{
			try {
				if(groundEvidence.contains(tunableVariable))
				{
					groundEvidence.changeFinding(new Finding(tunableVariable, neutralStateIndex));
				}else{
					groundEvidence.addFinding(new Finding(tunableVariable, neutralStateIndex));	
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
	
	/**
	 * Returns the sequence that leads to the highest utility according to a greedy algorithm
	 * @param probNet
	 * @param tunableVariables
	 * @param utilityVariable
	 * @param currentEvidence 
	 * @param neutralStateIndex
	 * @return
	 */
	public ArrayList<Tuning> getBestUtilitySequence(ProbNet probNet,
			ArrayList<Variable> tunableVariables, Variable utilityVariable,
			EvidenceCase currentEvidence, int neutralStateIndex)	{
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		ArrayList<Tuning> bestInterventionSequence = new ArrayList<Tuning>();
		EvidenceCase groundEvidence = getGroundEvidence(currentEvidence, tunableVariables, neutralStateIndex);
		double groundUtility = 0.0;
		inferenceAlgorithm.setPostResolutionEvidence(groundEvidence.getFindings());
		try {
			groundUtility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
		} catch (Exception e) {
			e.printStackTrace();
		} 		
		
		double bestInterventionUtility = groundUtility;
		do {
			groundUtility = bestInterventionUtility;
			Variable bestVariableToTune = null;
			int bestStateIndex = -1;
			for(Variable variableToTest : tunableVariables)
			{
				for(int i= 0; i < variableToTest.getNumStates(); ++i)
				{
					if(i != neutralStateIndex)
					{
						EvidenceCase evidence = new EvidenceCase(groundEvidence);
						double utility = Double.NEGATIVE_INFINITY;
						try {
							try {
								evidence.changeFinding(new Finding(variableToTest, i));
							} catch (InvalidStateException e) {
								// Not going to happen
							}
							inferenceAlgorithm.setPostResolutionEvidence(evidence.getFindings());
							try {
								utility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
							} catch (Exception e) {
								e.printStackTrace();
							} 
						} catch (IncompatibleEvidenceException e) {
							utility = Double.NEGATIVE_INFINITY;
						}
						if(utility > bestInterventionUtility)
						{
							bestInterventionUtility = utility;
							bestVariableToTune  = variableToTest;
							bestStateIndex = i;
						}
					}
				}
				
			}
			if(bestVariableToTune != null)
			{
				bestInterventionSequence.add(new Tuning(bestInterventionUtility - groundUtility,
						bestVariableToTune, bestVariableToTune
								.getStateName(bestStateIndex)));
				try {
					groundEvidence.changeFinding(new Finding(bestVariableToTune, bestStateIndex));
				} catch (InvalidStateException e) {
					// Not going to happen
					e.printStackTrace();
				} catch (IncompatibleEvidenceException e) {
					// Not going to happen
					e.printStackTrace();
				}
				tunableVariables.remove(bestVariableToTune);
			}
		}while(bestInterventionUtility > groundUtility);
		return bestInterventionSequence;
	}	
}
