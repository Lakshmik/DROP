
package org.drip.dynamics.physical;

import org.drip.dynamics.ito.R1StochasticDriver;
import org.drip.dynamics.process.R1VasicekStochasticEvolver;
import org.drip.numerical.common.NumberUtil;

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
 * <i>LangevinEvolver</i> implements the Noisy Elastic Relaxation Process in a Friction-Thermal Background.
 * 	The References are:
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
 * 		<li><i>LangevinEvolver</i> Constructor</li>
 * 		<li>Retrieve the Elasticity Coefficient</li>
 * 		<li>Retrieve the Damping Coefficient</li>
 * 		<li>Retrieve the Rest Length</li>
 * 		<li>Retrieve the Temperature</li>
 * 		<li>Retrieve the Equi-Partition Energy</li>
 * 		<li>Retrieve the Correlation Time</li>
 * 		<li>Retrieve the Stokes-Einstein Effective Diffusion Coefficient</li>
 * 		<li>Retrieve the Stokes-Einstein White Noise Variance</li>
 * 		<li>Retrieve the Fluctuation Co-variance</li>
 * 		<li>Retrieve the Fluctuation Correlation</li>
 * </ul>
 *
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/README.md">HJM, Hull White, LMM, and SABR Dynamic Evolution Models</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/physical/README.md">Implementation of Physical Process Dynamics</a></td></tr>
 *  </table>
 *	<br>
 *
 * @author Lakshmi Krishnamurthy
 */

public class LangevinEvolver
	extends R1VasicekStochasticEvolver
{
	private double _restLength = Double.NaN;
	private double _temperature = Double.NaN;
	private double _dampingCoefficient = Double.NaN;
	private double _elasticityCoefficient = Double.NaN;

	/**
	 * <i>LangevinEvolver</i> Constructor
	 * 
	 * @param elasticityCoefficient Elastic Coefficient
	 * @param dampingCoefficient Damping Coefficient
	 * @param restLength Rest Length
	 * @param temperature The Temperature
	 * @param r1StochasticDriver The Stochastic Driver
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public LangevinEvolver (
		final double elasticityCoefficient,
		final double dampingCoefficient,
		final double restLength,
		final double temperature,
		final R1StochasticDriver r1StochasticDriver)
		throws Exception
	{
		super (
			elasticityCoefficient / dampingCoefficient,
			restLength,
			Math.sqrt (2. * FundamentalConstants.BOLTZMANN * temperature / dampingCoefficient),
			r1StochasticDriver
		);

		if (!NumberUtil.IsValid (_elasticityCoefficient = elasticityCoefficient) ||
				0. >= _elasticityCoefficient ||
			!NumberUtil.IsValid (_dampingCoefficient = dampingCoefficient) || 0. >= _dampingCoefficient ||
			!NumberUtil.IsValid (_restLength = restLength) || 0. >= _restLength ||
			!NumberUtil.IsValid (_temperature = temperature) || 0. >= _temperature)
		{
			throw new Exception ("LangevinEvolver Constructor => Invalid Inputs");
		}
	}

	/**
	 * Retrieve the Elasticity Coefficient
	 * 
	 * @return The Elasticity Coefficient
	 */

	public double elasticityCoefficient()
	{
		return _elasticityCoefficient;
	}

	/**
	 * Retrieve the Damping Coefficient
	 * 
	 * @return The Damping Coefficient
	 */

	public double dampingCoefficient()
	{
		return _dampingCoefficient;
	}

	/**
	 * Retrieve the Rest Length
	 * 
	 * @return The Rest Length
	 */

	public double restLength()
	{
		return _restLength;
	}

	/**
	 * Retrieve the Temperature
	 * 
	 * @return The Temperature
	 */

	public double temperature()
	{
		return _temperature;
	}

	/**
	 * Retrieve the Equi-Partition Energy
	 * 
	 * @return The Equi-Partition Energy
	 */

	public double equiPartitionEnergy()
	{
		return 0.5 * FundamentalConstants.BOLTZMANN * _temperature;
	}

	/**
	 * Retrieve the Correlation Time
	 * 
	 * @return The Correlation Time
	 */

	public double correlationTime()
	{
		return _dampingCoefficient / _elasticityCoefficient;
	}

	/**
	 * Retrieve the Stokes-Einstein Effective Diffusion Coefficient
	 * 
	 * @return The Stokes-Einstein Effective Diffusion Coefficient
	 */

	public double stokesEinsteinEffectiveDiffusionCoefficient()
	{
		return FundamentalConstants.BOLTZMANN * _temperature / _dampingCoefficient;
	}

	/**
	 * Retrieve the Stokes-Einstein White Noise Variance
	 * 
	 * @return The Stokes-Einstein White Noise Variance
	 */

	public double whiteNoiseVariance()
	{
		return 2. * FundamentalConstants.BOLTZMANN * _temperature / _dampingCoefficient;
	}

	/**
	 * Retrieve the Fluctuation Co-variance
	 * 
	 * @param t The Time Snapshot
	 * 
	 * @return The Fluctuation Co-variance
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public double fluctuationCovariance (
		final double t)
		throws Exception
	{
		if (!NumberUtil.IsValid (t)) {
			throw new Exception ("LangevinEvolver::fluctuationCovariance => Invalid Inputs");
		}

		return FundamentalConstants.BOLTZMANN * _temperature *
			Math.exp (-1. * Math.abs (t) / correlationTime()) / _elasticityCoefficient;
	}

	/**
	 * Retrieve the Fluctuation Correlation
	 * 
	 * @param t The Time Snapshot
	 * 
	 * @return The Fluctuation Correlation
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public double fluctuationCorrelation (
		final double t)
		throws Exception
	{
		return fluctuationCovariance (t) / _restLength / _restLength;
	}
}
