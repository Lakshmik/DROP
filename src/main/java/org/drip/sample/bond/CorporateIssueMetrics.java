
package org.drip.sample.bond;

import java.util.Map;

import org.drip.analytics.date.*;
import org.drip.analytics.output.BondRVMeasures;
import org.drip.analytics.support.Helper;
import org.drip.param.creator.MarketParamsBuilder;
import org.drip.param.market.CurveSurfaceQuoteContainer;
import org.drip.param.quote.*;
import org.drip.param.valuation.*;
import org.drip.product.creator.BondBuilder;
import org.drip.product.credit.BondComponent;
import org.drip.product.definition.*;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.service.template.*;
import org.drip.state.discount.MergedDiscountForwardCurve;
import org.drip.state.govvie.GovvieCurve;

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
 * Copyright (C) 2015 Lakshmi Krishnamurthy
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
 * <i>CorporateIssueMetrics</i> demonstrates the Corporate Bond Pricing and Relative Value Measure Generation
 * 	Functionality.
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

public class CorporateIssueMetrics
{

	private static final MergedDiscountForwardCurve FundingCurve (
		final JulianDate spotDate,
		final String currency)
		throws Exception
	{
		String[] depositMaturityTenorArray =
		{
			"2D",
			"1W",
			"1M",
			"2M",
			"3M"
		};
		double[] depositQuoteArray =
		{
			0.00195, // 2D
			0.00176, // 1W
			0.00301, // 1M
			0.00401, // 2M
			0.00492  // 3M
		};
		double[] futuresQuoteArray =
		{
			0.00609,
			0.00687
		};
		String[] fixFloatMaturityTenorArray =
		{
			"01Y",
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
			0.00762, //  1Y
			0.01055, //  2Y
			0.01300, //  3Y
			0.01495, //  4Y
			0.01651, //  5Y
			0.01787, //  6Y
			0.01904, //  7Y
			0.02005, //  8Y
			0.02090, //  9Y
			0.02166, // 10Y
			0.02231, // 11Y
			0.02289, // 12Y
			0.02414, // 15Y
			0.02570, // 20Y
			0.02594, // 25Y
			0.02627, // 30Y
			0.02648, // 40Y
			0.02632  // 50Y
		};

		MergedDiscountForwardCurve fundingCurve = LatentMarketStateBuilder.SmoothFundingCurve (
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

		Component[] depositComponentArray = OTCInstrumentBuilder.FundingDeposit (
			spotDate,
			currency,
			depositMaturityTenorArray
		);

		Component[] futuresArray = ExchangeInstrumentBuilder.ForwardRateFuturesPack (
			spotDate,
			futuresQuoteArray.length,
			currency
		);

		Component[] fixFloatComponentArray = OTCInstrumentBuilder.FixFloatStandard (
			spotDate,
			currency,
			"ALL",
			fixFloatMaturityTenorArray,
			"MAIN",
			0.
		);

		ValuationParams valuationParams = new ValuationParams (spotDate, spotDate, currency);

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer =
			MarketParamsBuilder.Create (fundingCurve, null, null, null, null, null, null);

		System.out.println ("\n\t|-------------------------------------||");

		System.out.println ("\t|       DEPOSIT INPUT vs. CALC        ||");

		System.out.println ("\t|-------------------------------------||");

		for (int depositIndex = 0; depositIndex < depositComponentArray.length; ++depositIndex) {
			System.out.println (
				"\t| [" + depositComponentArray[depositIndex].maturityDate() + "] =" +
				FormatUtil.FormatDouble (
					depositComponentArray[depositIndex].measureValue (
						valuationParams,
						null,
						curveSurfaceQuoteContainer,
						null,
						"ForwardRate"
					),
					1,
					6,
					1.
				) + " |" + FormatUtil.FormatDouble (
					depositQuoteArray[depositIndex],
					1,
					6,
					1.
				) + " ||"
			);
		}

		System.out.println ("\t|-------------------------------------||");

		System.out.println ("\n\t|-------------------------------------||");

		System.out.println ("\t|       FUTURES INPUT vs. CALC        ||");

		System.out.println ("\t|-------------------------------------||");

		for (int futuresIndex = 0; futuresIndex < futuresArray.length; ++futuresIndex) {
			System.out.println (
				"\t| [" + futuresArray[futuresIndex].maturityDate() + "] =" + FormatUtil.FormatDouble (
					futuresArray[futuresIndex].measureValue (
						valuationParams,
						null,
						curveSurfaceQuoteContainer,
						null,
						"ForwardRate"
					),
					1,
					6,
					1.
				) + " |" + FormatUtil.FormatDouble (
					futuresQuoteArray[futuresIndex],
					1,
					6,
					1.
				) + " ||"
			);
		}

		System.out.println ("\t|-------------------------------------||");

		System.out.println ("\n\t|------------------------------------------------|| ");

		System.out.println ("\t|           FIX-FLOAT INPUTS vs CALIB            ||");

		System.out.println ("\t|------------------------------------------------||");

		for (int fixFloatIndex = 0; fixFloatIndex < fixFloatComponentArray.length; ++fixFloatIndex) {
			System.out.println (
				"\t| [" + fixFloatComponentArray[fixFloatIndex].maturityDate() + "] =" +
					FormatUtil.FormatDouble (
						fixFloatComponentArray[fixFloatIndex].measureValue (
							valuationParams,
							null,
							curveSurfaceQuoteContainer,
							null,
							"CalibSwapRate"
						),
						1,
						6,
						1.
					) + " |" + FormatUtil.FormatDouble (
						fixFloatQuoteArray[fixFloatIndex],
						1,
						6,
						1.
					) + " |" + FormatUtil.FormatDouble (
						fixFloatComponentArray[fixFloatIndex].measureValue (
							valuationParams,
							null,
							curveSurfaceQuoteContainer,
							null,
							"FairPremium"
						),
						1,
						6,
						1.
				) + " ||"
			);
		}

		System.out.println ("\t|------------------------------------------------||\n");

		return fundingCurve;
	}

	private static final void AccumulateBondMarketQuote (
		final CurveSurfaceQuoteContainer curveSurfaceQuoteContainer,
		final String[] onTheRunCodeArray,
		final double[] yieldArray)
		throws Exception
	{
		for (int onTheRunIndex = 0; onTheRunIndex < onTheRunCodeArray.length; ++onTheRunIndex) {
			ProductMultiMeasure productMultiMeasure = new ProductMultiMeasure();

			productMultiMeasure.addQuote ("Yield", new MultiSided ("mid", yieldArray[onTheRunIndex]), true);

			curveSurfaceQuoteContainer.setProductQuote (
				onTheRunCodeArray[onTheRunIndex],
				productMultiMeasure
			);
		}
	}

	private static final Map<String, GovvieCurve> GovvieCurve (
		final JulianDate spotDate,
		final String code,
		final double[] couponArray,
		final double[] yieldArray)
		throws Exception
	{
		JulianDate[] effectiveDateArray =
		{
			spotDate,
			spotDate,
			spotDate,
			spotDate,
			spotDate,
			spotDate,
			spotDate
		};

		JulianDate[] maturityDateArray =
		{
			spotDate.addTenor ("1Y"),
			spotDate.addTenor ("2Y"),
			spotDate.addTenor ("3Y"),
			spotDate.addTenor ("5Y"),
			spotDate.addTenor ("7Y"),
			spotDate.addTenor ("10Y"),
			spotDate.addTenor ("30Y")
		};

		Map<String, GovvieCurve> govvieCurveMap = LatentMarketStateBuilder.BumpedGovvieCurve (
			code,
			spotDate,
			effectiveDateArray,
			maturityDateArray,
			couponArray,
			yieldArray,
			"Yield",
			LatentMarketStateBuilder.SHAPE_PRESERVING,
			0.0001,
			false
		);

		BondComponent[] treasuryArray = TreasuryBuilder.FromCode (
			code,
			effectiveDateArray,
			maturityDateArray,
			couponArray
		);

		ValuationParams valuationParams = ValuationParams.Spot (spotDate.julian());

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer = new CurveSurfaceQuoteContainer();

		curveSurfaceQuoteContainer.setGovvieState (govvieCurveMap.get ("BASE"));

		System.out.println ("\n\t|-------------------------------------------||");

		System.out.println ("\t|       TREASURY INPUT vs CALIB YIELD       ||");

		System.out.println ("\t|-------------------------------------------||");

		for (int treasuryIndex = 0; treasuryIndex < treasuryArray.length; ++treasuryIndex) {
			int maturityDateJulian = treasuryArray[treasuryIndex].maturityDate().julian();

			System.out.println (
				"\t| " + treasuryArray[treasuryIndex].name() + " | " + FormatUtil.FormatDouble (
					yieldArray[treasuryIndex],
					1,
					3,
					100.
				) + "% | " + FormatUtil.FormatDouble (
					treasuryArray[treasuryIndex].yieldFromPrice (
						valuationParams,
						null,
						null,
						maturityDateJulian,
						1.,
						treasuryArray[treasuryIndex].priceFromYield (
							valuationParams,
							null,
							null,
							govvieCurveMap.get ("BASE").yld (maturityDateJulian)
						)
					),
					1,
					3,
					100.
				) + "% ||"
			);
		}

		System.out.println ("\t|-------------------------------------------||");

		return govvieCurveMap;
	}

	private static final Bond USDCorporate (
		final JulianDate effectiveDate,
		final JulianDate maturityDate,
		final double coupon)
		throws Exception
	{
		return BondBuilder.CreateSimpleFixed (
			"JPM " + FormatUtil.FormatDouble (coupon, 1, 4, 100.) + " " + maturityDate,
			"USD",
			"",
			coupon,
			2,
			"30/360",
			effectiveDate,
			maturityDate,
			null,
			null
		);
	}

	private static final double[] RVMeasures (
		final Bond[] bondArray,
		final JulianDate valueDate,
		final CurveSurfaceQuoteContainer curveSurfaceQuoteContainer,
		final double[] cleanPriceArray)
		throws Exception
	{
		JulianDate settleDate = valueDate.addBusDays (3, bondArray[0].currency());

		ValuationParams valuationParams =
			new ValuationParams (valueDate, settleDate, bondArray[0].currency());

		System.out.println ("\n\t|--------------------------------||");

		System.out.println ("\t| Trade Date       : " + valueDate + " ||");

		System.out.println ("\t| Cash Settle Date : " + settleDate + " ||");

		System.out.println ("\t|--------------------------------||\n");

		String curveMetrics = "";
		String secularMetrics = "";
		double[] oasArray = new double[bondArray.length];

		for (int bondIndex = 0; bondIndex < bondArray.length; ++bondIndex) {
			WorkoutInfo workoutInfo = bondArray[bondIndex].exerciseYieldFromPrice (
				valuationParams,
				curveSurfaceQuoteContainer,
				null,
				cleanPriceArray[bondIndex]
			);

			BondRVMeasures bondRVMeasures = bondArray[bondIndex].standardMeasures (
				valuationParams,
				null,
				curveSurfaceQuoteContainer,
				null,
				workoutInfo,
				cleanPriceArray[bondIndex]
			);

			secularMetrics += "\t| " + bondArray[bondIndex].name() + " | " +
				bondArray[bondIndex].effectiveDate() + " | " + bondArray[bondIndex].maturityDate() + " |  " +
				bondArray[bondIndex].firstCouponDate() + "  |" +
				FormatUtil.FormatDouble (cleanPriceArray[bondIndex], 3, 3, 100.) + " |" +
				FormatUtil.FormatDouble (workoutInfo.yield(), 1, 2, 100.) + "% | " +
				FormatUtil.FormatDouble (bondRVMeasures.macaulayDuration(), 2, 2, 1.) + "  | " +
				FormatUtil.FormatDouble (bondRVMeasures.modifiedDuration(), 2, 2, 10000.) + "  |  " +
				FormatUtil.FormatDouble (bondRVMeasures.yield01(), 2, 2, 10000.) + "  |" +
				FormatUtil.FormatDouble (bondRVMeasures.yield01(), 4, 0, 1000000.) + " |" +
				FormatUtil.FormatDouble (bondRVMeasures.convexity(), 1, 2, 1000000.) + " |   " +
				FormatUtil.FormatDouble (bondRVMeasures.bondBasis(), 3, 0, 10000.) + "     ||" + "\n";

			oasArray[bondIndex] = bondRVMeasures.oas();

			double cleanPriceOASUp = bondArray[bondIndex].priceFromOAS (
				valuationParams,
				curveSurfaceQuoteContainer,
				null,
				oasArray[bondIndex] + 0.0001
			);

			double cleanPriceOASDown = bondArray[bondIndex].priceFromOAS (
				valuationParams,
				curveSurfaceQuoteContainer,
				null,
				oasArray[bondIndex] - 0.0001
			);

			curveMetrics += "\t| " + bondArray[bondIndex].name() + " |" + FormatUtil.FormatDouble (
				cleanPriceArray[bondIndex],
				3,
				3,
				100.
			) + " |" + FormatUtil.FormatDouble (
				workoutInfo.yield(),
				1,
				2,
				100.
			) + "% |   " + FormatUtil.FormatDouble (
				bondRVMeasures.zSpread(),
				3,
				0,
				10000.
			) + "   |" + FormatUtil.FormatDouble (
				oasArray[bondIndex],
				3,
				0,
				10000.
			) + " | " + FormatUtil.FormatDouble (
				0.5 * (cleanPriceOASDown - cleanPriceOASUp) / cleanPriceArray[bondIndex],
				2,
				2,
				10000.
			) + "  |  " + FormatUtil.FormatDouble (
				(cleanPriceOASDown + cleanPriceOASUp - 2. * cleanPriceArray[bondIndex]) /
					cleanPriceArray[bondIndex],
				2,
				2,
				1000000.
			) + "   |" + FormatUtil.FormatDouble (
				bondRVMeasures.asw(),
				3,
				0,
				10000.
			) + " |  " + FormatUtil.FormatDouble (
				bondRVMeasures.gSpread(),
				3,
				0,
				10000.
			) + "    |   " + FormatUtil.FormatDouble (
				bondRVMeasures.iSpread(),
				3,
				0,
				10000.
			) + "   |    " + FormatUtil.FormatDouble (
				bondRVMeasures.tsySpread(),
				3,
				0,
				10000.
			) + "    |  " + Helper.BaseTsyBmk (
				valueDate.julian(),
				bondArray[bondIndex].maturityDate().julian()
			) + "  ||" + "\n";
		}

		System.out.println (
			"\t|----------------------------------------------------------------------------------------------------------------------------------------------||"
		);

		System.out.println (
			"\t|           BOND          | EFFECTIVE  |  MATURITY  | FIRST COUPON |  PRICE  | YIELD | MAC DUR | MOD DUR | YIELD 01 | DV01 | CONV | BOND BASIS ||"
			);

		System.out.println (
			"\t|----------------------------------------------------------------------------------------------------------------------------------------------||"
		);

		System.out.print (secularMetrics);

		System.out.println (
			"\t|----------------------------------------------------------------------------------------------------------------------------------------------||\n"
		);

		System.out.println (
			"\t|-------------------------------------------------------------------------------------------------------------------------------------||"
		);

		System.out.println (
			"\t|           BOND          |  PRICE  | YIELD | Z SPREAD | OAS | OAS DUR |  OAS CONV | ASW | G SPREAD | I SPREAD | TSY SPREAD | TSY BMK ||"
		);

		System.out.println (
			"\t|-------------------------------------------------------------------------------------------------------------------------------------||"
		);

		System.out.print (curveMetrics);

		System.out.println (
			"\t|-------------------------------------------------------------------------------------------------------------------------------------||"
		);

		return oasArray;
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

		JulianDate spotDate = DateUtil.CreateFromYMD (2015, DateUtil.DECEMBER, 8);

		String currency = "USD";
		String treasuryCode = "UST";

		MergedDiscountForwardCurve fundingCurve = FundingCurve (spotDate, currency);

		double[] treasuryCouponArray =
		{
			0.0100,
			0.0100,
			0.0125,
			0.0150,
			0.0200,
			0.0225,
			0.0300
		};

		double[] treasuryYieldArray =
		{
			0.00692,
			0.00945,
			0.01257,
			0.01678,
			0.02025,
			0.02235,
			0.02972
		};

		Map<String, GovvieCurve> govvieCurveMap = GovvieCurve (
			spotDate,
			treasuryCode,
			treasuryCouponArray,
			treasuryYieldArray
		);

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer = MarketParamsBuilder.Create (
			fundingCurve,
			null,
			null,
			null,
			null,
			null,
			null
		);

		curveSurfaceQuoteContainer.setGovvieState (govvieCurveMap.get ("BASE"));

		AccumulateBondMarketQuote (
			curveSurfaceQuoteContainer,
			new String[]
			{
				"01YON",
				"02YON",
				"03YON",
				"05YON",
				"07YON",
				"10YON",
				"30YON"
			},
			treasuryYieldArray
		);

		Bond[] corporateBondArray =
		{
			USDCorporate (
				DateUtil.CreateFromYMD (2007, 12, 20),
				DateUtil.CreateFromYMD (2018,  1, 15),
				0.06000
			),
			USDCorporate (
				DateUtil.CreateFromYMD (1996,  7, 25),
				DateUtil.CreateFromYMD (2025,  7, 15),
				0.07750
			),
			USDCorporate (
				DateUtil.CreateFromYMD (1996, 10, 29),
				DateUtil.CreateFromYMD (2026, 10, 15),
				0.07625
			),
			USDCorporate (
				DateUtil.CreateFromYMD (2014, 12,  9),
				DateUtil.CreateFromYMD (2026, 12, 15),
				0.04125
			),
			USDCorporate (
				DateUtil.CreateFromYMD (1997,  4, 29),
				DateUtil.CreateFromYMD (2027,  4, 29),
				0.08000
			),
			USDCorporate (
				DateUtil.CreateFromYMD (2014,  9, 25),
				DateUtil.CreateFromYMD (2027, 10,  1),
				0.04250
			),
			USDCorporate (
				DateUtil.CreateFromYMD (2008,  5, 22),
				DateUtil.CreateFromYMD (2038,  5, 15),
				0.06400
			),
			USDCorporate (
				DateUtil.CreateFromYMD (2011,  7, 21),
				DateUtil.CreateFromYMD (2041,  7, 15),
				0.05600
			)
		};

		double[] cleanPriceArray =
		{
			1.08529,
			1.27021,
			1.27274,
			1.01235,
			1.31537,
			1.02263,
			1.27570,
			1.17460
		};

		double[] oasArray = RVMeasures (
			corporateBondArray,
			spotDate,
			curveSurfaceQuoteContainer,
			cleanPriceArray
		);

		ValuationParams valuationParams =
			new ValuationParams (spotDate, spotDate.addBusDays (3, currency), currency);

		System.out.println (
			"\n\t|------------------------------------------------------------------------------------------------------------------------------------------------------||"
		);

		System.out.print ("\t|           BOND        ");

		for (Map.Entry<String, GovvieCurve> meGovvieCurve : govvieCurveMap.entrySet()) {
			String scenarioKey = meGovvieCurve.getKey();

			if ("BASE".equalsIgnoreCase (scenarioKey) || "BUMP".equalsIgnoreCase (scenarioKey)) {
				continue;
			}

			System.out.print (" | " + scenarioKey);
		}

		System.out.println (" ||");

		System.out.println (
			"\t|------------------------------------------------------------------------------------------------------------------------------------------------------||"
		);

		for (int oasIndex = 0; oasIndex < oasArray.length; ++oasIndex) {
			System.out.print ("\t| " + corporateBondArray[oasIndex].name());

			for (Map.Entry<String, GovvieCurve> meGovvieCurve : govvieCurveMap.entrySet()) {
				String scenarioKey = meGovvieCurve.getKey();

				if ("BASE".equalsIgnoreCase (scenarioKey) || "BUMP".equalsIgnoreCase (scenarioKey)) {
					continue;
				}

				curveSurfaceQuoteContainer.setGovvieState (meGovvieCurve.getValue());

				System.out.print (" |     " +
					FormatUtil.FormatDouble (
						(
							cleanPriceArray[oasIndex] - corporateBondArray[oasIndex].priceFromOAS (
								valuationParams,
								curveSurfaceQuoteContainer,
								null,
								oasArray[oasIndex]
							)
						) / cleanPriceArray[oasIndex],
						2,
						2,
						10000.
					) + "     "
				);
			}

			System.out.println (" ||");
		}

		System.out.println (
			"\t|------------------------------------------------------------------------------------------------------------------------------------------------------||"
		);

		EnvManager.TerminateEnv();
	}
}
