/*
 * Copyright 2012 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import org.openmarkov.core.exception.IncompatibleEvidenceException;
import org.openmarkov.core.exception.InvalidStateException;
import org.openmarkov.core.exception.NotEvaluableNetworkException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.inference.InferenceAlgorithm;
import org.openmarkov.core.inference.annotation.InferenceManager;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.inference.likelihoodWeighting.LikelihoodWeighting;

public class UtilityCalculator {

	private double groundUtility;
	private EvidenceCase groundEvidence;
	private LikelihoodWeighting inferenceAlgorithm = null;
	
	public class TuningUtility implements Comparable
	{
		private double utility;
		private Variable variable;
		private String state;
		
		public double getUtility() {
			return utility;
		}
		public Variable getVariable() {
			return variable;
		}
		public String getState() {
			return state;
		}
		public TuningUtility(double utility, Variable variable, String value) {
			super();
			this.utility = utility;
			this.variable = variable;
			this.state = value;
		}
		@Override
		public int compareTo(Object arg0) {
			int result = 1;
			if(arg0 instanceof TuningUtility)
			{
				if(utility > ((TuningUtility)arg0).getUtility())
					result = -1;
				else if (utility == ((TuningUtility)arg0).getUtility())
					result = 0;
			}
			return result;
		}
		@Override
		public String toString() {
			StringBuilder sb = new StringBuilder();
			sb.append(variable.getName());
			sb.append("(");
			sb.append(state);
			sb.append(")=");
			sb.append(utility);
			return sb.toString();
		}
		
		
	}
	
	public class TuningUtilities
	{
		private HashMap<Variable, Double> utilities;
		private String state;
		private Variable variable;
		
		public HashMap<Variable, Double> getUtilities() {
			return utilities;
		}

		public Variable getVariable() {
			return variable;
		}
		
		public String getState() {
			return state;
		}
		public TuningUtilities(HashMap<Variable, Double> utilities, Variable variableToTest, String value) {
			super();
			this.variable = variableToTest;
			this.utilities = utilities;
			this.state = value;
		}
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

	ArrayList<TuningUtility> getUtility(ProbNet probNet,
			Variable utilityVariable, ArrayList<Variable> tunableVariables,
			int neutralStateIndex) {

		LikelihoodWeighting inferenceAlgorithm = null;
		ArrayList<TuningUtility> utilities = new ArrayList<UtilityCalculator.TuningUtility>();
		try {
			inferenceAlgorithm = new LikelihoodWeighting(probNet);
			inferenceAlgorithm.setSampleSize(1000);
		
			for(Variable variableToTest : tunableVariables)
			{
				for(int i= 0; i < variableToTest.getNumStates(); ++i)
				{
					if(i != neutralStateIndex)
					{
						double utility = Double.NEGATIVE_INFINITY;
						try
						{
							EvidenceCase evidence = new EvidenceCase();
							for(Variable otherVariable : tunableVariables)
							{
								try {
									if(!variableToTest.equals(otherVariable))
									{
											evidence.addFinding(new Finding(otherVariable, neutralStateIndex));
									}else
									{
											evidence.addFinding(new Finding(otherVariable, i));
									}
								} catch (InvalidStateException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}					
							}
							inferenceAlgorithm.setPostResolutionEvidence(evidence.getFindings());
							try {
								utility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
							} catch (Exception e) {
								e.printStackTrace();
							} 
						}catch (IncompatibleEvidenceException e) {
							e.printStackTrace();
						}
						utilities.add(new TuningUtility(utility, variableToTest, variableToTest.getStateName(i)));
					}
				}
			}
		} catch (NotEvaluableNetworkException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		Collections.sort(utilities);
		return utilities;
	}
	
	/**
	 * Returns an array of tuning utilities
	 * @param probNet
	 * @param tunableVariables
	 * @param neutralStateIndex
	 * @return
	 */
	ArrayList<TuningUtilities> getUtilities(ProbNet probNet, ArrayList<Variable> tunableVariables,
			int neutralStateIndex) {

		InferenceManager inferenceManager = new InferenceManager();
		InferenceAlgorithm inferenceAlgorithm = inferenceManager.getDefaultInferenceAlgorithm(probNet);
		ArrayList<TuningUtilities> tuningUtilities = new ArrayList<UtilityCalculator.TuningUtilities>();
		
		for(Variable variableToTest : tunableVariables)
		{
			for(int i= 0; i < variableToTest.getNumStates(); ++i)
			{
				if(i != neutralStateIndex)
				{
					HashMap<Variable,TablePotential>  probsAndUtilities =  null;
					try
					{
						EvidenceCase evidence = new EvidenceCase();
						for(Variable otherVariable : tunableVariables)
						{
							try {
								if(!variableToTest.equals(otherVariable))
								{
										evidence.addFinding(new Finding(otherVariable, neutralStateIndex));
								}else
								{
										evidence.addFinding(new Finding(otherVariable, i));
								}
							} catch (InvalidStateException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
						inferenceAlgorithm.setPostResolutionEvidence(evidence.getFindings());
						try {
							probsAndUtilities = inferenceAlgorithm.getProbsAndUtilities();
						} catch (Exception e) {
							e.printStackTrace();
						} 
					}catch(IncompatibleEvidenceException e)
					{
						
					}
					HashMap<Variable,Double> utilities = new HashMap<Variable, Double>();
					for(ProbNode probNode: probNet.getProbNodes())
					{
						if(probNode.getNodeType() == NodeType.UTILITY)
						{
							if(probsAndUtilities == null)
							{
								utilities.put(probNode.getVariable(), Double.NEGATIVE_INFINITY);
							}else {
								utilities.put(probNode.getVariable(), probsAndUtilities.get(probNode.getVariable()).values[0]);
							}
						}
					}
					tuningUtilities.add(new TuningUtilities(utilities, variableToTest, variableToTest.getStateName(i)));
				}
			}
		}
		return tuningUtilities;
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
	public ArrayList<TuningUtility> getBestUtilitySequence(ProbNet probNet,
			ArrayList<Variable> tunableVariables, Variable utilityVariable,
			EvidenceCase currentEvidence, int neutralStateIndex)	{
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		ArrayList<TuningUtility> bestInterventionSequence = new ArrayList<UtilityCalculator.TuningUtility>();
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
				bestInterventionSequence.add(new TuningUtility(bestInterventionUtility - groundUtility,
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
	
	public TuningUtility getBestTuning(ProbNet probNet,
			ArrayList<Variable> tunableVariables, Variable utilityVariable,
			EvidenceCase currentEvidence, int neutralStateIndex)	{
		LikelihoodWeighting inferenceAlgorithm = getInferenceAlgorithm(probNet);
		groundEvidence = getGroundEvidence(currentEvidence, tunableVariables, neutralStateIndex);
		groundUtility = 0.0;
		inferenceAlgorithm.setPostResolutionEvidence(groundEvidence.getFindings());
		try {
			groundUtility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
		} catch (Exception e) {
			e.printStackTrace();
		} 		
		
		return getNext(probNet, tunableVariables, utilityVariable, currentEvidence, neutralStateIndex);
	}
	
	public TuningUtility getNext(ProbNet probNet,
				ArrayList<Variable> tunableVariables, Variable utilityVariable,
				EvidenceCase currentEvidence, int neutralStateIndex)
	{
		TuningUtility bestTuning = null;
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
			bestTuning = new TuningUtility(bestInterventionUtility - groundUtility,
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
}
