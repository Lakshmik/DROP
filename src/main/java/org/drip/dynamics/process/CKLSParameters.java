
package org.drip.dynamics.process;

import org.drip.numerical.common.NumberUtil;
import org.drip.service.common.FormatUtil;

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
 * <i>CKLSParameters</i> contains the Parameters for the R<sup>1</sup> Chan-Karolyi-Longstaff-Sanders 1992
 * 	Stochastic Evolver. The References are:
 *  
 * 	<br><br>
 *  <ul>
 * 		<li>
 * 			Cai, Y., S. Wang (2015): Central Limit Theorem and Moderate Deviation Principle for the CKL
 * 				Model with small Random Perturbation <i>Statistics and Probability Letters</i> <b>98</b> 6-11
 * 		</li>
 * 		<li>
 * 			Chan, K. C., A. G. Karolyi, F. A. Longstaff, and A. B. Sanders (1992): An Empirical Comparison of
 * 				Alternative Models of the Short-Term Interest Rate <i>Journal of Finance</i> <b>47 (3)</b>
 * 				1209-1227
 * 		</li>
 * 		<li>
 * 			Dell’Aquila, R., E. Ronchetti, and F. Trojani (2003): Robust GMM Analysis of Models of the
 * 				Short-rate Process <i>Journal of Empirical Finance</i> <b>10 (3)</b> 373-397
 * 		</li>
 * 		<li>
 * 			Fan, J., J, Jiang, C. Zhang, and Z. Zhou (2003): Time-dependent Diffusion Models for Term
 * 				Structure Dynamics <i>Statistica Sinica</i> <b>13 (4)</b> 965-992
 * 		</li>
 * 		<li>
 * 			Kokabisaghi, S., E. J. Pauwels, K. van Muelder, and A. B. Dorsman (2018): Are these Shocks for
 * 				Real? Sensitivity Analysis of the Significance of the Wavelet Response to some CKLS Processes
 * 				<i>International Journal of Financial Studies</i> <b>6 (3)</b> 76-87
 * 		</li>
 *  </ul>
 *
 * 	It provides the following Functions:
 *
 *  <ul>
 * 		<li>Construct the Chan-Karolyi-Longstaff-Sanders (1992) Instance of the CKLS Parameters</li>
 * 		<li>Construct the Vasicek Instance of the CKLS Parameters</li>
 * 		<li>Construct the Cox-Ingersoll-Ross Instance of the CKLS Parameters</li>
 * 		<li>Construct the Dothian Instance of the CKLS Parameters</li>
 * 		<li>Construct the GBM Instance of the CKLS Parameters</li>
 * 		<li>Construct the Black-Scholes-Merton Instance of the CKLS Parameters</li>
 * 		<li>Construct the Brennan-Schwartz Instance of the CKLS Parameters</li>
 * 		<li>Construct the CIR-VR Instance of the CKLS Parameters</li>
 * 		<li>Construct the CEV Instance of the CKLS Parameters</li>
 * 		<li>Construct the Ornstein-Uhlenbeck Instance of the CKLS Parameters</li>
 * 		<li><i>CKLSParameters</i> Constructor</li>
 * 		<li>Retrieve the Mean Reversion Speed</li>
 * 		<li>Retrieve the Mean Reversion Level</li>
 * 		<li>Retrieve the Volatility Coefficient</li>
 * 		<li>Retrieve the CKLS Volatility Exponent</li>
 * 		<li>'JSON-ize' the Prefixed State</li>
 * 		<li>'JSON-ize' the State</li>
 *	</ul>
 *
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/README.md">HJM, Hull White, LMM, and SABR Dynamic Evolution Models</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/process/README.md">Ito-Dynamics Based Stochastic Process</a></td></tr>
 *  </table>
 *	<br>
 *
 * @author Lakshmi Krishnamurthy
 */

public class CKLSParameters
{
	private double _meanReversionLevel = Double.NaN;
	private double _meanReversionSpeed = Double.NaN;
	private double _volatilityExponent = Double.NaN;
	private double _volatilityCoefficient = Double.NaN;

	/**
	 * Construct the Chan-Karolyi-Longstaff-Sanders (1992) Instance of the CKLS Parameters
	 * 
	 * @param alpha Alpha
	 * @param beta Beta
	 * @param sigma Sigma
	 * @param gamma Gamma
	 * 
	 * @return The Chan-Karolyi-Longstaff-Sanders (1992) Instance of the CKLS Parameters
	 */

	public static final CKLSParameters ChanKarolyiLongstaffSanders (
		final double alpha,
		final double beta,
		final double sigma,
		final double gamma)
	{
		try {
			return new CKLSParameters (-beta, -alpha / beta, sigma, 0.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Vasicek Instance of the CKLS Parameters
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatilityCoefficient The Volatility Coefficient
	 * 
	 * @return The Vasicek Instance of the CKLS Parameters
	 */

	public static final CKLSParameters Vasicek (
		final double meanReversionSpeed,
		final double meanReversionLevel,
		final double volatilityCoefficient)
	{
		try {
			return new CKLSParameters (meanReversionSpeed, meanReversionLevel, volatilityCoefficient, 0.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Cox-Ingersoll-Ross Instance of the CKLS Parameters
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatilityCoefficient The Volatility Coefficient
	 * 
	 * @return The Cox-Ingersoll-Ross Instance of the CKLS Parameters
	 */

	public static final CKLSParameters CoxIngersollRoss (
		final double meanReversionSpeed,
		final double meanReversionLevel,
		final double volatilityCoefficient)
	{
		try {
			return new CKLSParameters (meanReversionSpeed, meanReversionLevel, volatilityCoefficient, 0.5);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Dothian Instance of the CKLS Parameters
	 * 
	 * @param volatility The Volatility
	 * 
	 * @return The Dothian Instance of the CKLS Parameters
	 */

	public static final CKLSParameters Dothian (
		final double volatility)
	{
		try {
			return new CKLSParameters (0., 0., volatility, 1.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the GBM Instance of the CKLS Parameters
	 * 
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatility The Volatility
	 * 
	 * @return The GBM Instance of the CKLS Parameters
	 */

	public static final CKLSParameters GBM (
		final double meanReversionLevel,
		final double volatility)
	{
		try {
			return new CKLSParameters (0., meanReversionLevel, volatility, 1.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Black-Scholes-Merton Instance of the CKLS Parameters
	 * 
	 * @param beta Beta
	 * @param volatility The Volatility
	 * 
	 * @return The Black-Scholes-Merton Instance of the CKLS Parameters
	 */

	public static final CKLSParameters BlackScholesMerton (
		final double beta,
		final double volatility)
	{
		try {
			return new CKLSParameters (0., -beta, volatility, 1.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Brennan-Schwartz Instance of the CKLS Parameters
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatility The Volatility
	 * 
	 * @return The Brennan-Schwartz Instance of the CKLS Parameters
	 */

	public static final CKLSParameters BrennanSchwartz (
		final double meanReversionSpeed,
		final double meanReversionLevel,
		final double volatility)
	{
		try {
			return new CKLSParameters (meanReversionSpeed, meanReversionLevel, volatility, 1.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the CIR-VR Instance of the CKLS Parameters
	 * 
	 * @param volatilityCoefficient The Volatility Coefficient
	 * 
	 * @return The CIR-VR Instance of the CKLS Parameters
	 */

	public static final CKLSParameters CIRVR (
		final double volatilityCoefficient)
	{
		try {
			return new CKLSParameters (0., 0., volatilityCoefficient, 1.5);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the CEV Instance of the CKLS Parameters
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param volatilityCoefficient The Volatility Coefficient
	 * @param volatilityExponent The Volatility Exponent
	 * 
	 * @return The CEV Instance of the CKLS Parameters
	 */

	public static final CKLSParameters CEV (
		final double meanReversionSpeed,
		final double volatilityCoefficient,
		final double volatilityExponent)
	{
		try {
			return new CKLSParameters (0., meanReversionSpeed, volatilityCoefficient, volatilityExponent);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Construct the Ornstein-Uhlenbeck Instance of the CKLS Parameters
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param volatility The Volatility
	 * 
	 * @return The Ornstein-Uhlenbeck Instance of the CKLS Parameters
	 */

	public static final CKLSParameters OrnsteinUhlenbeck (
		final double meanReversionSpeed,
		final double volatility)
	{
		try {
			return new CKLSParameters (meanReversionSpeed, 0., volatility, 0.);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * <i>CKLSParameters</i> Constructor
	 * 
	 * @param meanReversionSpeed The Mean Reversion Speed
	 * @param meanReversionLevel The Mean Reversion Level
	 * @param volatilityCoefficient The Volatility Coefficient
	 * @param volatilityExponent The Volatility Exponent
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public CKLSParameters (
		final double meanReversionSpeed,
		final double meanReversionLevel,
		final double volatilityCoefficient,
		final double volatilityExponent)
		throws Exception
	{
		if (!NumberUtil.IsValid (_meanReversionSpeed = meanReversionSpeed) || 0. > _meanReversionSpeed ||
			!NumberUtil.IsValid (_meanReversionLevel = meanReversionLevel) || 0. > _meanReversionLevel ||
			!NumberUtil.IsValid (_volatilityCoefficient = volatilityCoefficient) ||
				0. > _volatilityCoefficient ||
			!NumberUtil.IsValid (_volatilityExponent = volatilityExponent) || 0. > _volatilityExponent)
		{
			throw new Exception ("CKLSParameters Constructor => Invalid Inputs");
		}
	}

	/**
	 * Retrieve the Mean Reversion Speed
	 * 
	 * @return The Mean Reversion Speed
	 */

	public double meanReversionSpeed()
	{
		return _meanReversionSpeed;
	}

	/**
	 * Retrieve the Mean Reversion Level
	 * 
	 * @return The Mean Reversion Level
	 */

	public double meanReversionLevel()
	{
		return _meanReversionLevel;
	}

	/**
	 * Retrieve the Volatility Coefficient
	 * 
	 * @return The Volatility Coefficient
	 */

	public double volatilityCoefficient()
	{
		return _volatilityCoefficient;
	}

	/**
	 * Retrieve the CKLS Volatility Exponent
	 * 
	 * @return The CKLS Volatility Exponent
	 */

	public double volatilityExponent()
	{
		return _volatilityExponent;
	}

	/**
	 * 'JSON-ize' the Prefixed State
	 * 
	 * @param prefix The JSON Prefix
	 * 
	 * @return The 'JSON-ize'd State
	 */

	public String toString (
		final String prefix)
	{
		return prefix + "[" +
			"Mean Reversion Speed: " + FormatUtil.FormatDouble (_meanReversionSpeed, 1, 4, 1.) + "; " +
			"Mean Reversion Level: " + FormatUtil.FormatDouble (_meanReversionLevel, 1, 4, 1.) + "; " +
			"Volatility Coefficient: " + FormatUtil.FormatDouble (_volatilityCoefficient, 1, 4, 1.) + "; " +
			"Volatility Exponent: " + FormatUtil.FormatDouble (_volatilityExponent, 1, 4, 1.) +
		"]";
	}

	/**
	 * 'JSON-ize' the State
	 * 
	 * @return The 'JSON-ize'd State
	 */

	public @Override String toString()
	{
		return toString ("");
	}
}
