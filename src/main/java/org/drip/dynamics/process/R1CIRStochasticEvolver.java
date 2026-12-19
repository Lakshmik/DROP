
package org.drip.dynamics.process;

import org.drip.dynamics.ito.R1StochasticDriver;
import org.drip.dynamics.ito.R1WienerDriver;
import org.drip.dynamics.kolmogorov.R1FokkerPlanckCIR;
import org.drip.dynamics.kolmogorov.SteadyStateDistribution;
import org.drip.function.definition.R1ToR1;
import org.drip.function.definition.R2ToR1;
import org.drip.measure.chisquare.R1NonCentral;
import org.drip.measure.chisquare.R1NonCentralParameters;
import org.drip.measure.statistics.PopulationCentralMeasures;
import org.drip.numerical.common.NumberUtil;
import org.drip.specialfunction.bessel.ModifiedFirstFrobeniusSeriesEstimator;
import org.drip.specialfunction.digamma.CumulativeSeriesEstimator;
import org.drip.specialfunction.gamma.EulerIntegralSecondKind;
import org.drip.specialfunction.incompletegamma.LowerEulerIntegral;

/*
 * -*- mode: java; tab-width: 4; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 */

/*!
 * Copyright (C) 2030 Lakshmi Krishnamurthy
 * Copyright (C) 2029 Lakshmi Krishnamurthy
 * Copyright (C) 2028 Lakshmi Krishnamurthy
 * Copyright (C) 2027 Lakshmi Krishnamurthy
 * Copyright (C) 2026 Lakshmi Krishnamurthy
 * Copyright (C) 2025 Lakshmi Krishnamurthy
 * Copyright (C) 2024 Lakshmi Krishnamurthy
 * Copyright (C) 2023 Lakshmi Krishnamurthy
 * Copyright (C) 2022 Lakshmi Krishnamurthy
 * Copyright (C) 2021 Lakshmi Krishnamurthy
 * Copyright (C) 2020 Lakshmi Krishnamurthy
 * Copyright (C) 2019 Lakshmi Krishnamurthy
 * 
 *  This file is part of DROP, an open-source library targeting analytics/risk, transaction cost analytics,
 *  	asset liability management analytics, capital, exposure, and margin analytics, valuation adjustment
 *  	analytics, and portfolio construction analytics within and across fixed income, credit, commodity,
 *  	equity, FX, and structured products. It also includes auxiliary libraries for algorithm support,
 *  	numerical analysis, numerical optimization, spline builder, model validation, statistical learning,
 *  	graph builder/navigator, and computational support.
 *  
 *  	https://lakshmidrip.github.io/DROP/
 *  
 *  DROP is composed of three modules:
 *  
 *  - DROP Product Core - https://lakshmidrip.github.io/DROP-Product-Core/
 *  - DROP Portfolio Core - https://lakshmidrip.github.io/DROP-Portfolio-Core/
 *  - DROP Computational Core - https://lakshmidrip.github.io/DROP-Computational-Core/
 * 
 * 	DROP Product Core implements libraries for the following:
 * 	- Fixed Income Analytics
 * 	- Loan Analytics
 * 	- Transaction Cost Analytics
 * 
 * 	DROP Portfolio Core implements libraries for the following:
 * 	- Asset Allocation Analytics
 *  - Asset Liability Management Analytics
 * 	- Capital Estimation Analytics
 * 	- Exposure Analytics
 * 	- Margin Analytics
 * 	- XVA Analytics
 * 
 * 	DROP Computational Core implements libraries for the following:
 * 	- Algorithm Support
 * 	- Computation Support
 * 	- Function Analysis
 *  - Graph Algorithm
 *  - Model Validation
 * 	- Numerical Analysis
 * 	- Numerical Optimizer
 * 	- Spline Builder
 *  - Statistical Learning
 * 
 * 	Documentation for DROP is Spread Over:
 * 
 * 	- Main                     => https://lakshmidrip.github.io/DROP/
 * 	- Wiki                     => https://github.com/lakshmiDRIP/DROP/wiki
 * 	- GitHub                   => https://github.com/lakshmiDRIP/DROP
 * 	- Repo Layout Taxonomy     => https://github.com/lakshmiDRIP/DROP/blob/master/Taxonomy.md
 * 	- Javadoc                  => https://lakshmidrip.github.io/DROP/Javadoc/index.html
 * 	- Technical Specifications => https://github.com/lakshmiDRIP/DROP/tree/master/Docs/Internal
 * 	- Release Versions         => https://lakshmidrip.github.io/DROP/version.html
 * 	- Community Credits        => https://lakshmidrip.github.io/DROP/credits.html
 * 	- Issues Catalog           => https://github.com/lakshmiDRIP/DROP/issues
 * 
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *   	you may not use this file except in compliance with the License.
 *   
 *  You may obtain a copy of the License at
 *  	http://www.apache.org/licenses/LICENSE-2.0
 *  
 *  Unless required by applicable law or agreed to in writing, software
 *  	distributed under the License is distributed on an "AS IS" BASIS,
 *  	WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  
 *  See the License for the specific language governing permissions and
 *  	limitations under the License.
 */

/**
 * <i>R1CIRStochasticEvolver</i> implements the R<sup>1</sup> Cos-Ingersoll-Ross Stochastic Evolver. The
 * 	References are:
 *  
 * 	<br><br>
 *  <ul>
 * 		<li>
 * 			Doob, J. L. (1942): The Brownian Movement and Stochastic Equations <i>Annals of Mathematics</i>
 * 				<b>43 (2)</b> 351-369
 * 		</li>
 * 		<li>
 * 			Gardiner, C. W. (2009): <i>Stochastic Methods: A Handbook for the Natural and Social Sciences
 * 				4<sup>th</sup> Edition</i> <b>Springer-Verlag</b>
 * 		</li>
 * 		<li>
 * 			Kadanoff, L. P. (2000): <i>Statistical Physics: Statics, Dynamics, and Re-normalization</i>
 * 				<b>World Scientific</b>
 * 		</li>
 * 		<li>
 * 			Karatzas, I., and S. E. Shreve (1991): <i>Brownian Motion and Stochastic Calculus 2<sup>nd</sup>
 * 				Edition</i> <b>Springer-Verlag</b>
 * 		</li>
 * 		<li>
 * 			Risken, H., and F. Till (1996): <i>The Fokker-Planck Equation – Methods of Solution and
 * 				Applications</i> <b>Springer</b>
 * 		</li>
 *  </ul>
 *
 * 	It provides the following Functions:
 *
 *  <ul>
 * 		<li>Construct a Weiner Instance of <i>R1CIRStochasticEvolver</i> Process</li>
 * 		<li><i>R1CIRStochasticEvolver</i> Constructor</li>
 * 		<li>Indicate it the Evolution includes Zero, or is strictly Positive</li>
 * 		<li>Compute the Expected Value of x at a time t from a Starting Value x0</li>
 * 		<li>Compute the Time Variance of x across at a Time Value t</li>
 * 		<li>Estimate the Temporal Central Measures for the Underlier given the Delta 0 Starting PDF</li>
 * 		<li>Generate the Steady State Measures</li>
 * 		<li>Generate the Future Value Distribution at Time t</li>
 * 		<li>Construct the Fokker Planck PDF Generator corresponding to R<sup>1</sup> Stochastic Evolver</li>
 *	</ul>
 *
 *  <ul>
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/README.md">HJM, Hull White, LMM, and SABR Dynamic Evolution Models</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/process/README.md">Ito-Dynamics Based Stochastic Process</a></td></tr>
 *  </ul>
 *
 * @author Lakshmi Krishnamurthy
 */

public class R1CIRStochasticEvolver
	extends R1CKLSStochasticEvolver
{

	/**
	 * Construct a Weiner Instance of <i>R1CIRStochasticEvolver</i> Process
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatility The Volatility
	 * @param timeWidth Wiener Time Width
	 * 
	 * @return Weiner Instance of <i>R1CIRStochasticEvolver</i> Process
	 */

	public static R1CIRStochasticEvolver Wiener (
		final double meanReversionSpeed,
		final double meanReversionLevel,
		final double volatility,
		final double timeWidth)
	{
		try {
			return new R1CIRStochasticEvolver (
				meanReversionSpeed,
				meanReversionLevel,
				volatility,
				new R1WienerDriver (timeWidth)
			);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * <i>R1CIRStochasticEvolver</i> Constructor
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatilityCoefficient The Volatility Coefficient
	 * @param r1StochasticDriver The Stochastic Driver
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public R1CIRStochasticEvolver (
		final double meanReversionSpeed,
		final double meanReversionLevel,
		final double volatilityCoefficient,
		final R1StochasticDriver r1StochasticDriver)
		throws Exception
	{
		super (
			CKLSParameters.CoxIngersollRoss (meanReversionSpeed, meanReversionLevel, volatilityCoefficient),
			r1StochasticDriver
		);
	}

	/**
	 * Indicate it the Evolution includes Zero, or is strictly Positive
	 * 
	 * @return TRUE - Evoltuion is Strictly Positive
	 */

	public boolean evolutionStrictlyPositive()
	{
		CKLSParameters cklsParameters = cklsParameters();

		double volatilityCoefficient = cklsParameters.volatilityCoefficient();

		return 2. * cklsParameters.meanReversionSpeed() * cklsParameters.meanReversionLevel() >=
			volatilityCoefficient * volatilityCoefficient;
	}

	/**
	 * Compute the Expected Value of x at a time t from a Starting Value x0
	 * 
	 * @param x0 Starting Variate
	 * @param t Time
	 * 
	 * @return Expected Value of x
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public double mean (
		final double x0,
		final double t)
		throws Exception
	{
		if (!NumberUtil.IsValid (x0) || !NumberUtil.IsValid (t) || 0. > t) {
			throw new Exception ("R1CIRStochasticEvolver::mean => Invalid Inputs");
		}

		double timeDecayFactor = Math.exp (-1. * cklsParameters().meanReversionSpeed() * t);

		return x0 * timeDecayFactor + cklsParameters().meanReversionLevel() * (1. - timeDecayFactor);
	}

	/**
	 * Compute the Time Variance of x across at a Time Value t
	 * 
	 * @param x0 Starting Variate
	 * @param t Time t
	 * 
	 * @return Time Variance of x
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public double timeVariance (
		final double x0,
		final double t)
		throws Exception
	{
		if (!NumberUtil.IsValid (t) || 0. > t) {
			throw new Exception ("R1CIRStochasticEvolver::timeCovariance => Invalid Inputs");
		}

		double volatilityCoefficient = cklsParameters().volatilityCoefficient();

		double meanReversionSpeed = cklsParameters().meanReversionSpeed();

		double timeDecayFactor = Math.exp (-1. * meanReversionSpeed * t);

		double oneMinusTimeDecayFactor = 1. - timeDecayFactor;

		return volatilityCoefficient * volatilityCoefficient / meanReversionSpeed * oneMinusTimeDecayFactor *
			(x0 * timeDecayFactor + 0.5 * cklsParameters().meanReversionLevel() * oneMinusTimeDecayFactor);
	}

	/**
	 * Estimate the Temporal Central Measures for the Underlier given the Delta 0 Starting PDF
	 * 
	 * @param x0 The X Anchor for the Delta Function
	 * @param t The Forward Time
	 * 
	 * @return The Temporal Central Measures for the Underlier
	 */

	@Override public PopulationCentralMeasures temporalPopulationCentralMeasures (
		final double x0,
		final double t)
	{
		try {
			return new PopulationCentralMeasures (mean (x0, t), timeVariance (x0, t));
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Generate the Steady State Measures
	 * 
	 * @param x0 Starting Variate
	 * 
	 * @return The Steady State Measures
	 */

	@Override public SteadyStateDistribution steadyStateDistribution (
		final double x0)
	{
		double volatility = cklsParameters().volatilityCoefficient();

		try {
			return new SteadyStateDistribution (
				new PopulationCentralMeasures (
					cklsParameters().meanReversionLevel(),
					0.5 * volatility * volatility / cklsParameters().meanReversionSpeed()
				),
				null
			);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Generate the Future Value Distribution at Time t
	 * 
	 * @param r0 Starting Variate
	 * @param t Time
	 * 
	 * @return The Future Value Distribution
	 */

	@Override public R1NonCentral futureValueDistribution (
		final double r0,
		final double t)
	{
		if (!NumberUtil.IsValid (r0) || !NumberUtil.IsValid (t) || 0. > t) {
			return null;
		}

		int digammaTermCount = 1000;
		int besselFirstTermCount = 20;

		CKLSParameters cklsParameters = cklsParameters();

		double ePowerMinusAT = Math.exp (-1. * cklsParameters.meanReversionSpeed() * t);

		R1ToR1 gammaEstimator = new EulerIntegralSecondKind (null);

		try {
			return new R1NonCentral (
				new R1NonCentralParameters (
					cklsParameters.meanReversionLevel() * (1. - ePowerMinusAT),
					r0 * ePowerMinusAT
				),
				gammaEstimator,
				CumulativeSeriesEstimator.AbramowitzStegun2007 (digammaTermCount),
				new R2ToR1() {
					@Override public double evaluate (
						final double s,
						final double t)
						throws Exception
					{
						return new LowerEulerIntegral (null, t).evaluate (s);
					}
				},
				ModifiedFirstFrobeniusSeriesEstimator.Standard (gammaEstimator, besselFirstTermCount)
			);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Fokker Planck PDF Generator corresponding to R<sup>1</sup> Stochastic Evolver
	 * 
	 * @return The Fokker Planck PDF Generator corresponding to R<sup>1</sup> Stochastic Evolver
	 */

	@Override public R1FokkerPlanckCIR fokkerPlanckGenerator()
	{
		try {
			return new R1FokkerPlanckCIR (cklsParameters());
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}
