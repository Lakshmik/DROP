
package org.drip.sample.athl;

import org.drip.execution.athl.*;
import org.drip.execution.parameters.AssetFlowSettings;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;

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
 * Copyright (C) 2018 Lakshmi Krishnamurthy
 * Copyright (C) 2017 Lakshmi Krishnamurthy
 * Copyright (C) 2016 Lakshmi Krishnamurthy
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
 * <i>EquityMarketImpactDRI</i> demonstrates the Reconciliation of the Equity Market Impact with that
 * 	determined empirically by Almgren, Thum, Hauptmann, and Li (2005), using the Parameterization of Almgren
 * 	(2003) for DRI. The References are:
 *  
 * <br><br>
 *  <ul>
 *  	<li>
 * 			Almgren, R., and N. Chriss (1999): Value under Liquidation <i>Risk</i> <b>12 (12)</b>
 *  	</li>
 *  	<li>
 * 			Almgren, R., and N. Chriss (2000): Optimal Execution of Portfolio Transactions <i>Journal of
 * 				Risk</i> <b>3 (2)</b> 5-39
 *  	</li>
 *  	<li>
 * 			Almgren, R. (2003): Optimal Execution with Nonlinear Impact Functions and Trading-Enhanced Risk
 * 				<i>Applied Mathematical Finance</i> <b>10 (1)</b> 1-18
 *  	</li>
 *  	<li>
 * 			Almgren, R., and N. Chriss (2003): Bidding Principles <i>Risk</i> 97-102
 *  	</li>
 *  	<li>
 * 			Almgren, R., C. Thum, E. Hauptmann, and H. Li (2005): Equity Market Impact <i>Risk</i> <b>18
 * 				(7)</b> 57-62
 *  	</li>
 *  </ul>
 *  
 *	<br>
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/TransactionCostAnalyticsLibrary.md">Transaction Cost Library</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/sample/README.md">DROP API Construction and Usage</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/sample/athl/README.md">Almgren, Thum, Hauptmann, and Li (2005) Calibration</a></td></tr>
 *  </table>
 *	<br>
 * 
 * @author Lakshmi Krishnamurthy
 */

public class EquityMarketImpactDRI
{

	private static final void TemporaryImpactReconciler (
		final TemporaryImpact temporaryImpact,
		final double tradeSize,
		final double time,
		final double normalizedTemporaryImpactReconciler,
		final double denormalizedTemporaryImpactReconciler,
		final double denormalizedPermanentImpact,
		final double realizedImpactReconciler)
		throws Exception
	{
		double denormalizedTemporaryImpact = temporaryImpact.evaluate (tradeSize, time);

		System.out.println (
			"\t| " + FormatUtil.FormatDouble (
				time,
				1,
				1,
				1.
			) + " | " + FormatUtil.FormatDouble (
				temporaryImpact.evaluate (
					tradeSize / (temporaryImpact.assetFlowSettings().averageDailyVolume() * time)
				),
				1,
				3,
				1.
			) + " | " + FormatUtil.FormatDouble (
				normalizedTemporaryImpactReconciler,
				1,
				3,
				1.
			) + " || " + FormatUtil.FormatDouble (
				denormalizedTemporaryImpact,
				2,
				0,
				100.
			) + " | " + FormatUtil.FormatDouble (
				denormalizedTemporaryImpactReconciler,
				2,
				0,
				1.
			) + " ||" + FormatUtil.FormatDouble (
				denormalizedPermanentImpact + denormalizedTemporaryImpact,
				2,
				0,
				100.
			) + " | " + FormatUtil.FormatDouble (
				realizedImpactReconciler,
				2,
				0,
				1.
			) + " ||"
		);
	}

	/**
	 * Entry Point
	 * 
	 * @param argumentArray Command Line Argument Array
	 * 
	 * @throws Exception Thrown on Error/Exception Situation
	 */

	public static final void main (
		final String[] argumentArray)
		throws Exception
	{
		EnvManager.InitEnv ("", true);

		double tradeTime = 1.;
		String assetName = "DRI";
		double tradeSize = 192900.;
		double dailyVolatility = 2.26;
		double averageDailyVolume = 1929000.;
		double sharesOutstanding = 168000000.;

		double inverseTurnoverReconciler = 87.092;
		double normalizedTradeSizeReconciler = 0.1;
		double normalizedPermanentImpactReconciler = 0.096;
		double denormalizedPermanentImpactReconciler = 21.679;
		double[] timeArray =
		{
			0.1,
			0.2,
			0.5
		};
		double[] normalizedTemporaryImpactReconcilerArray =
		{
			0.142,
			0.094,
			0.054
		};
		double[] denormalizedTemporaryImpactReconcilerArray =
		{
			32,
			21,
			12
		};
		double[] realizedImpactReconcilerArray = new double[] {
			43,
			32,
			23
		};

		AssetFlowSettings assetFlowSettings = new AssetFlowSettings (
			assetName,
			averageDailyVolume,
			sharesOutstanding,
			dailyVolatility
		);

		TemporaryImpact temporaryImpact = new TemporaryImpact (assetFlowSettings);

		PermanentImpactNoArbitrage permanentImpactNoArbitrage =
			new PermanentImpactNoArbitrage (assetFlowSettings);

		double denormalizedPermanentImpact = permanentImpactNoArbitrage.evaluate (tradeSize, tradeTime);

		System.out.println();

		System.out.println ("\t|-------------------------------------------||");

		System.out.println ("\t|  Asset                   =>  " + assetName);

		System.out.println (
			"\t|  Average Daily Volume    => " + FormatUtil.FormatDouble (averageDailyVolume, 1, 0, 1.)
		);

		System.out.println (
			"\t|  Shares Outstanding      => " + FormatUtil.FormatDouble (sharesOutstanding, 1, 0, 1.)
		);

		System.out.println (
			"\t|  Daily Volatility        => " + FormatUtil.FormatDouble (dailyVolatility, 1, 2, 1.) + "%"
		);

		System.out.println (
			"\t|  Trade Size              => " + FormatUtil.FormatDouble (tradeSize, 1, 0, 1.)
		);

		System.out.println ("\t|-------------------------------------------||\n");

		System.out.println ("\t|------------------------------------------------------||");

		System.out.println ("\t| ALMGREN, THUM, HAUPTMANN, and LI (2005) PERM. RECON  ||");

		System.out.println ("\t|------------------------------------------------------||");

		System.out.println (
			"\t|  Inverse Turn-over              => " +
			FormatUtil.FormatDouble (assetFlowSettings.inverseTurnover(), 2, 3, 1.) + " | " +
			FormatUtil.FormatDouble (inverseTurnoverReconciler, 2, 3, 1.) + " ||"
		);

		System.out.println (
			"\t|  Normalized Trade Size          => " + FormatUtil.FormatDouble (
				assetFlowSettings.normalizeTradeSize (tradeSize, tradeTime),
				2,
				3,
				1.
			) + " | " + FormatUtil.FormatDouble (
				normalizedTradeSizeReconciler,
				2,
				3,
				1.
			) + " ||"
		);

		System.out.println (
			"\t|  Normalized Permanent Impact    => " + FormatUtil.FormatDouble (
				2. * permanentImpactNoArbitrage.evaluate (
					tradeSize / (assetFlowSettings.averageDailyVolume() * tradeTime)
				),
				2,
				3,
				1.
			) + " | " + FormatUtil.FormatDouble (
				normalizedPermanentImpactReconciler,
				2,
				3,
				1.
			) + " ||"
		);

		System.out.println (
			"\t|  De-normalized Permanent Impact => " +
			FormatUtil.FormatDouble (2. * denormalizedPermanentImpact, 2, 3, 100.) + " | " +
			FormatUtil.FormatDouble (denormalizedPermanentImpactReconciler, 2, 3, 1.) + " ||"
		);

		System.out.println ("\t|------------------------------------------------------||\n");

		System.out.println ("\t|-------------------------------------------------||");

		System.out.println ("\t|    TEMPORARY IMPACT PARAMETERS RECONCILIATION   ||");

		System.out.println ("\t|-------------------------------------------------||");

		System.out.println ("\t|        L -> R:                                  ||");

		System.out.println ("\t|                - Time                           ||");

		System.out.println ("\t|                - Normalized K (Computed)        ||");

		System.out.println ("\t|                - Normalized K (Reconciler)      ||");

		System.out.println ("\t|                - De-normalized K (Computed)     ||");

		System.out.println ("\t|                - De-normalized K (Reconciler)   ||");

		System.out.println ("\t|                - De-normalized J (Computed)     ||");

		System.out.println ("\t|                - De-normalized J (Reconciler)   ||");

		System.out.println ("\t|-------------------------------------------------||");

		for (int timeIndex = 0; timeIndex < timeArray.length; ++timeIndex) {
			TemporaryImpactReconciler (
				temporaryImpact,
				tradeSize,
				timeArray[timeIndex],
				normalizedTemporaryImpactReconcilerArray[timeIndex],
				denormalizedTemporaryImpactReconcilerArray[timeIndex],
				denormalizedPermanentImpact,
				realizedImpactReconcilerArray[timeIndex]
			);
		}

		System.out.println ("\t|-------------------------------------------------||\n");

		EnvManager.TerminateEnv();
	}
}
