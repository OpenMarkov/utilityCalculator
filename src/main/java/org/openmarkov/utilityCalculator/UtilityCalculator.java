/*
 * Copyright 2012 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.utilityCalculator;

import java.util.ArrayList;
import java.util.Collections;

import org.openmarkov.core.exception.IncompatibleEvidenceException;
import org.openmarkov.core.exception.InvalidStateException;
import org.openmarkov.core.inference.InferenceAlgorithm;
import org.openmarkov.core.inference.annotation.InferenceManager;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;

public class UtilityCalculator {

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
	}
	
	ArrayList<TuningUtility> getUtilities(ProbNet probNet,
			Variable utilityVariable, ArrayList<Variable> tunableVariables, int defaultStateIndex)
			throws InvalidStateException, IncompatibleEvidenceException {
		InferenceManager inferenceManager = new InferenceManager();
		InferenceAlgorithm inferenceAlgorithm = inferenceManager.getDefaultInferenceAlgorithm(probNet);
		ArrayList<TuningUtility> utilities = new ArrayList<UtilityCalculator.TuningUtility>();
		
		for(Variable variableToTest : tunableVariables)
		{
			for(int i= 0; i < variableToTest.getNumStates(); ++i)
			{
				if(i != defaultStateIndex)
				{
					EvidenceCase evidence = new EvidenceCase();
					for(Variable otherVariable : tunableVariables)
					{
						if(!variableToTest.equals(otherVariable))
						{
							evidence.addFinding(new Finding(otherVariable, defaultStateIndex));
						}else
						{
							evidence.addFinding(new Finding(otherVariable, i));
						}
					}
					inferenceAlgorithm.setEvidence(evidence);
					double utility = 0.0;
					try {
						utility = inferenceAlgorithm.getProbsAndUtilities().get(utilityVariable).values[0];
					} catch (Exception e) {
						e.printStackTrace();
					} 
					utilities.add(new TuningUtility(utility, variableToTest, variableToTest.getStateName(i)));
				}
			}
		}
		Collections.sort(utilities);
		return utilities;
	}
	 
	ArrayList<TuningUtility> getBestUtilitySequence(int stepNumber, ProbNet probNet, ArrayList<Variable> tunableVariables)
	{
		return null;
	}
}
