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

	ArrayList<Tuning> getUtility(ProbNet probNet,
			Variable utilityVariable, ArrayList<Variable> tunableVariables,
			int neutralStateIndex) {

		LikelihoodWeighting inferenceAlgorithm = null;
		ArrayList<Tuning> utilities = new ArrayList<Tuning>();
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
						utilities.add(new Tuning(utility, variableToTest, variableToTest.getStateName(i)));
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



}
