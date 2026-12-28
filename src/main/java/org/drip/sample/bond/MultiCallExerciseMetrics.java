
package org.drip.sample.bond;

import org.drip.analytics.date.*;
import org.drip.analytics.output.BondEOSMetrics;
import org.drip.measure.dynamics.DiffusionEvaluatorLogarithmic;
import org.drip.measure.realization.DiffusionEvolver;
import org.drip.measure.statistics.UnivariateCentralMeasures;
import org.drip.param.creator.MarketParamsBuilder;
import org.drip.param.valuation.ValuationParams;
import org.drip.product.creator.BondBuilder;
import org.drip.product.credit.BondComponent;
import org.drip.product.params.EmbeddedOptionSchedule;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.service.template.LatentMarketStateBuilder;
import org.drip.state.discount.MergedDiscountForwardCurve;
import org.drip.state.sequence.GovvieBuilderSettings;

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
 * <i>MultiCallExerciseMetrics</i> demonstrates the Simulations of the Per-Path Callable Bond OAS Based
 * 	Exercise Metrics.
 *  
 *	<br>
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/sample/README.md">DROP API Construction and Usage</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/sample/bond/README.md">Bullet, EOS Bond Metrics + Curve</a></td></tr>
 *  </table>
 *	<br>
 * 
 * @author Lakshmi Krishnamurthy
 */

public class MultiCallExerciseMetrics
{

	private static final MergedDiscountForwardCurve FundingCurve (
		final JulianDate spotDate,
		final String currency,
		final double bump)
		throws Exception
	{
		String[] depositMaturityTenorArray =
		{
			"2D"
		};
		double[] depositQuoteArray =
		{
			0.0111956 + bump // 2D
		};
		double[] futuresQuoteArray =
		{
			0.011375 + bump,	// 98.8625
			0.013350 + bump,	// 98.6650
			0.014800 + bump,	// 98.5200
			0.016450 + bump,	// 98.3550
			0.017850 + bump,	// 98.2150
			0.019300 + bump		// 98.0700
		};
		String[] fixFloatMaturityTenorArray =
		{
			"02Y",
			"03Y",
			"04Y",
			"05Y",
			"06Y",
			"07Y",
			"08Y",
			"09Y",
			"10Y",
			"11Y",
			"12Y",
			"15Y",
			"20Y",
			"25Y",
			"30Y",
			"40Y",
			"50Y"
		};
		double[] fixFloatQuoteArray =
		{
			0.017029 + bump, //  2Y
			0.019354 + bump, //  3Y
			0.021044 + bump, //  4Y
			0.022291 + bump, //  5Y
			0.023240 + bump, //  6Y
			0.024025 + bump, //  7Y
			0.024683 + bump, //  8Y
			0.025243 + bump, //  9Y
			0.025720 + bump, // 10Y
			0.026130 + bump, // 11Y
			0.026495 + bump, // 12Y
			0.027230 + bump, // 15Y
			0.027855 + bump, // 20Y
			0.028025 + bump, // 25Y
			0.028028 + bump, // 30Y
			0.027902 + bump, // 40Y
			0.027655 + bump  // 50Y
		};

		return LatentMarketStateBuilder.SmoothFundingCurve (
			spotDate,
			currency,
			depositMaturityTenorArray,
			depositQuoteArray,
			"ForwardRate",
			futuresQuoteArray,
			"ForwardRate",
			fixFloatMaturityTenorArray,
			fixFloatQuoteArray,
			"SwapRate"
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

		int pathCount = 500;
		double cleanPrice = 1.08641;

		JulianDate spotDate = DateUtil.CreateFromYMD (2017, DateUtil.MARCH, 24);

		int[] exerciseDateArray =
		{
			DateUtil.CreateFromYMD (2019, 12,  1).julian(),
			DateUtil.CreateFromYMD (2020, 12,  1).julian(),
			DateUtil.CreateFromYMD (2021, 12,  1).julian(),
			DateUtil.CreateFromYMD (2022, 12,  1).julian(),
			DateUtil.CreateFromYMD (2023, 12,  1).julian(),
			DateUtil.CreateFromYMD (2024, 12,  1).julian(),
			DateUtil.CreateFromYMD (2025, 12,  1).julian(),
			DateUtil.CreateFromYMD (2026, 12,  1).julian(),
			DateUtil.CreateFromYMD (2027, 12,  1).julian(),
			DateUtil.CreateFromYMD (2028, 12,  1).julian(),
			DateUtil.CreateFromYMD (2029, 12,  1).julian(),
			DateUtil.CreateFromYMD (2030, 12,  1).julian(),
			DateUtil.CreateFromYMD (2031, 12,  1).julian(),
			DateUtil.CreateFromYMD (2032, 12,  1).julian(),
			DateUtil.CreateFromYMD (2033, 12,  1).julian(),
			DateUtil.CreateFromYMD (2034, 12,  1).julian(),
			DateUtil.CreateFromYMD (2035, 12,  1).julian(),
			DateUtil.CreateFromYMD (2036, 12,  1).julian(),
			DateUtil.CreateFromYMD (2037, 12,  1).julian(),
			DateUtil.CreateFromYMD (2038, 12,  1).julian(),
		};

		double[] exercisePriceArray =
		{
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
			1.,
		};

		JulianDate effectiveDate = DateUtil.CreateFromYMD (2009, 12, 3);

		JulianDate maturityDate = DateUtil.CreateFromYMD (2039, 12, 1);

		int frequency = 2;
		double coupon = 0.06558;
		double volatility = 0.1;
		String cusip = "033177XV3";
		String dayCount = "30/360";
		String treasuryCode = "UST";
		String[] tenorArray =
		{
			"01Y",
			"02Y",
			"03Y",
			"05Y",
			"07Y",
			"10Y",
			"20Y",
			"30Y"
		};
		double[] treasuryCouponArray =
		{
			0.0100,
			0.0100,
			0.0125,
			0.0150,
			0.0200,
			0.0225,
			0.0250,
			0.0300
		};
		double[] treasuryYieldArray =
		{
			0.0083,	//  1Y
			0.0122, //  2Y
			0.0149, //  3Y
			0.0193, //  5Y
			0.0227, //  7Y
			0.0248, // 10Y
			0.0280, // 20Y
			0.0308  // 30Y
		};

		BondComponent bond = BondBuilder.CreateSimpleFixed (
			cusip,
			"USD",
			"",
			coupon,
			frequency,
			dayCount,
			effectiveDate,
			maturityDate,
			null,
			null
		);

		bond.setEmbeddedCallSchedule (
			new EmbeddedOptionSchedule (
				exerciseDateArray,
				exercisePriceArray,
				false,
				30,
				false,
				Double.NaN,
				"",
				Double.NaN
			)
		);

		GovvieBuilderSettings govvieBuilderSettings = new GovvieBuilderSettings (
			spotDate,
			treasuryCode,
			tenorArray,
			treasuryCouponArray,
			treasuryYieldArray
		);

		BondEOSMetrics bondEOSMetrics = bond.callMetrics (
			ValuationParams.Spot (
				spotDate.julian()
			),
			MarketParamsBuilder.Create (
				FundingCurve (spotDate, "USD", 0.),
				govvieBuilderSettings.groundState(),
				null,
				null,
				null,
				null,
				null
			),
			null,
			cleanPrice,
			govvieBuilderSettings,
			new DiffusionEvolver (
				DiffusionEvaluatorLogarithmic.Standard (0., volatility)
			),
			pathCount
		);

		UnivariateCentralMeasures optimalExerciseOASCentralMeasures = bondEOSMetrics.optimalExerciseOAS();

		UnivariateCentralMeasures optimalExercisePVCentralMeasures = bondEOSMetrics.optimalExerciseValue();

		UnivariateCentralMeasures optimalExercisePriceCentralMeasures =
			bondEOSMetrics.optimalExercisePrice();

		UnivariateCentralMeasures optimalExerciseOASCentralMeasuresGap =
			bondEOSMetrics.optimalExerciseOASGap();

		UnivariateCentralMeasures optimalExerciseDurationCentralMeasures =
			bondEOSMetrics.optimalExerciseDuration();

		UnivariateCentralMeasures optimalExerciseConvexityCentralMeasures =
			bondEOSMetrics.optimalExerciseConvexity();

		System.out.println();

		System.out.println ("\t||-------------------------------------------------------------||");

		System.out.println (
			"\t||  OAS             => " + FormatUtil.FormatDouble (bondEOSMetrics.oas(), 3, 1, 10000.) +
				"                                  ||"
		);

		System.out.println (
			"\t||  OAS Duration    =>   " +
				FormatUtil.FormatDouble (bondEOSMetrics.oasDuration(), 1, 1, 10000.) +
				"                                  ||"
		);

		System.out.println (
			"\t||  OAS Convexity   =>   " +
				FormatUtil.FormatDouble (bondEOSMetrics.oasConvexity(), 1, 1, 1000000.) +
				"                                  ||"
		);

		System.out.println (
			"\t||  OAS To Maturity => " + FormatUtil.FormatDouble (bondEOSMetrics.oasTM(), 3, 1, 10000.) +
				"                                  ||"
		);

		System.out.println ("\t||-------------------------------------------------------------||");

		System.out.println();

		System.out.println ("\t||-------------------------------------------------------------||");

		System.out.println ("\t||        Optimal Exercise Price                               ||");

		System.out.println ("\t||        Optimal Exercise Value                               ||");

		System.out.println ("\t||        Optimal Exercise OAS                                 ||");

		System.out.println ("\t||        Optimal Exercise OAS Gap                             ||");

		System.out.println ("\t||        Optimal Exercise Duration                            ||");

		System.out.println ("\t||        Optimal Exercise Convexity                           ||");

		System.out.println ("\t||-------------------------------------------------------------||");

		System.out.println (
			"\t|| AVERAGE => " +
			FormatUtil.FormatDouble (optimalExercisePriceCentralMeasures.average(), 3, 2, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExercisePVCentralMeasures.average(), 2, 1, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasures.average(), 3, 1, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasuresGap.average(), 3, 0, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseDurationCentralMeasures.average(), 2, 2, 10000.) + " | "
				+
			FormatUtil.FormatDouble (optimalExerciseConvexityCentralMeasures.average(), 1, 2, 1000000.) +
				" ||"
		);

		System.out.println (
			"\t||  ERROR  => " +
			FormatUtil.FormatDouble (optimalExercisePriceCentralMeasures.error(), 3, 2, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExercisePVCentralMeasures.error(), 2, 1, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasures.error(), 3, 1, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasuresGap.error(), 3, 0, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseDurationCentralMeasures.error(), 2, 2, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseConvexityCentralMeasures.error(), 1, 2, 1000000.) + " ||"
		);

		System.out.println (
			"\t|| MAXIMUM => " +
			FormatUtil.FormatDouble (optimalExercisePriceCentralMeasures.maximum(), 3, 2, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExercisePVCentralMeasures.maximum(), 2, 1, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasures.maximum(), 3, 1, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasuresGap.maximum(), 3, 0, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseDurationCentralMeasures.maximum(), 2, 2, 10000.) + " | "
				+
			FormatUtil.FormatDouble (optimalExerciseConvexityCentralMeasures.maximum(), 1, 2, 1000000.) +
				" ||"
		);

		System.out.println (
			"\t|| MINIMUM => " +
			FormatUtil.FormatDouble (optimalExercisePriceCentralMeasures.minimum(), 3, 2, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExercisePVCentralMeasures.minimum(), 2, 1, 100.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasures.minimum(), 3, 1, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseOASCentralMeasuresGap.minimum(), 3, 0, 10000.) + " | " +
			FormatUtil.FormatDouble (optimalExerciseDurationCentralMeasures.minimum(), 2, 2, 10000.) + " | "
				+
			FormatUtil.FormatDouble (optimalExerciseConvexityCentralMeasures.minimum(), 1, 2, 1000000.) +
				" ||"
		);

		System.out.println ("\t||-------------------------------------------------------------||");

		System.out.println();

		EnvManager.TerminateEnv();
	}
}
