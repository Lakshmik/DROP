
package org.drip.sample.bond;

/*
 * Credit Product imports
 */

import org.drip.analytics.date.*;
import org.drip.analytics.daycount.Convention;
import org.drip.analytics.support.*;
import org.drip.market.otc.*;
import org.drip.param.definition.*;
import org.drip.param.market.*;
import org.drip.param.quote.*;
import org.drip.param.valuation.*;
import org.drip.product.definition.*;
import org.drip.product.govvie.TreasuryComponent;
import org.drip.product.rates.*;
import org.drip.analytics.output.BondRVMeasures;
import org.drip.param.creator.*;
import org.drip.product.creator.*;
import org.drip.product.credit.BondComponent;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.service.template.TreasuryBuilder;
import org.drip.state.creator.*;
import org.drip.state.discount.MergedDiscountForwardCurve;
import org.drip.state.govvie.GovvieCurve;
import org.drip.state.identifier.ForwardLabel;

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
 * Copyright (C) 2014 Lakshmi Krishnamurthy
 * Copyright (C) 2013 Lakshmi Krishnamurthy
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
 * <i>RelativeValueMeasuresGeneration</i> is a Bond RV Measures Generation Sample demonstrating the
 * invocation and usage of Bond RV Measures functionality. It shows the following:
 * 
 * <ul>
 * 	<li>
 * 		Create the discount/treasury curve from rates/treasury instruments.
 * 	</li>
 * 	<li>
 * 		Compute the work-out date given the price.
 * 	</li>
 * 	<li>
 * 		Compute and display the base RV measures to the work-out date.
 * 	</li>
 * 	<li>
 * 		Compute and display the bumped RV measures to the work-out date.
 * 	</li>
 * </ul>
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

public class RelativeValueMeasuresGeneration
{

	private static final FixFloatComponent OTCIRS (
		final JulianDate spotDate,
		final String currency,
		final String maturityTenor,
		final double coupon)
	{
		return IBORFixedFloatContainer.ConventionFromJurisdiction (
			currency,
			"ALL",
			maturityTenor,
			"MAIN"
		).createFixFloatComponent (
			spotDate,
			maturityTenor,
			coupon,
			0.,
			1.
		);
	}

	private static MergedDiscountForwardCurve BuildRatesCurveFromInstruments (
		final JulianDate startDate,
		final String[] cashTenorArray,
		final double[] cashRateArray,
		final String[] irsTenorArray,
		final double[] irsRateArray,
		final double bump,
		final String currency)
		throws Exception
	{
		int intrumentCount = cashTenorArray.length + irsRateArray.length;
		int dateArray[] = new int[intrumentCount];
		double rateArray[] = new double[intrumentCount];
		double calibrationValueArray[] = new double[intrumentCount];
		String calibrationMeasureArray[] = new String[intrumentCount];
		CalibratableComponent calibrationComponentArray[] = new CalibratableComponent[intrumentCount];

		JulianDate cashEffectiveDate = startDate.addBusDays (1, currency);

		for (int cashIndex = 0; cashIndex < cashTenorArray.length; ++cashIndex) {
			rateArray[cashIndex] = Double.NaN;
			calibrationMeasureArray[cashIndex] = "Rate";
			calibrationValueArray[cashIndex] = cashRateArray[cashIndex] + bump;

			calibrationComponentArray[cashIndex] = SingleStreamComponentBuilder.Deposit (
				cashEffectiveDate,
				new JulianDate (
					dateArray[cashIndex] = cashEffectiveDate.addTenor (cashTenorArray[cashIndex]).julian()
				),
				ForwardLabel.Create (
					currency,
					cashTenorArray[cashIndex]
				)
			);
		}

		JulianDate irsEffectiveDate = startDate.addBusDays (2, currency);

		for (int irsIndex = 0; irsIndex < irsTenorArray.length; ++irsIndex) {
			rateArray[irsIndex + cashTenorArray.length] = Double.NaN;
			calibrationMeasureArray[irsIndex + cashTenorArray.length] = "SwapRate";
			calibrationValueArray[irsIndex + cashTenorArray.length] = irsRateArray[irsIndex] + bump;

			dateArray[irsIndex + cashTenorArray.length] =
				irsEffectiveDate.addTenor (irsTenorArray[irsIndex]).julian();

			calibrationComponentArray[irsIndex + cashTenorArray.length] =
				OTCIRS (irsEffectiveDate, currency, irsTenorArray[irsIndex], 0.);
		}

		return ScenarioDiscountCurveBuilder.NonlinearBuild (
			startDate,
			currency,
			calibrationComponentArray,
			calibrationValueArray,
			calibrationMeasureArray,
			null
		);
	}

	private static final TreasuryComponent[] OTRTreasurySet (
		final JulianDate date,
		final String[] tenorArray,
		final double[] couponArray)
		throws Exception
	{
		TreasuryComponent treasuryArray[] = new TreasuryComponent[tenorArray.length];

		for (int tenorIndex = 0; tenorIndex < tenorArray.length; ++tenorIndex) {
			treasuryArray[tenorIndex] = TreasuryBuilder.FromCode (
				"UST",
				date,
				date.addTenor (tenorArray[tenorIndex]),
				couponArray[tenorIndex]
			);
		}

		return treasuryArray;
	}

	private static final GovvieCurve BuildOnTheRunGovvieCurve (
		final JulianDate date,
		final Bond[] treasuryArray,
		final double[] yieldArray)
		throws Exception
	{
		return ScenarioGovvieCurveBuilder.CubicPolyShapePreserver (
			"UST",
			"UST",
			treasuryArray[0].currency(),
			date.julian(),
			treasuryArray,
			yieldArray,
			"Yield"
		);
	}

	private static final CaseInsensitiveTreeMap<ProductQuote> MakeTSYQuotes (
		final String[] treasuryTenorArray,
		final double[] treasuryYieldArray)
		throws Exception
	{
		CaseInsensitiveTreeMap<ProductQuote> treasuryQuoteMap = new CaseInsensitiveTreeMap<ProductQuote>();

		for (int treasuryTenorIndex = 0;
			treasuryTenorIndex < treasuryTenorArray.length;
			++treasuryTenorIndex)
		{
			ProductMultiMeasure productMultiMeasure = new ProductMultiMeasure();

			productMultiMeasure.addQuote (
				"Yield",
				new MultiSided ("mid", treasuryYieldArray[treasuryTenorIndex], Double.NaN),
				true
			);

			treasuryQuoteMap.put (treasuryTenorArray[treasuryTenorIndex] + "ON", productMultiMeasure);
		}

		return treasuryQuoteMap;
	}

	private static final boolean PrintRVMeasures (
		final String prefix,
		final BondRVMeasures bondRVMeasures)
	{
		if (null == bondRVMeasures) {
			return false;
		}

		System.out.println (
			prefix + "ASW: " + FormatUtil.FormatDouble (bondRVMeasures.asw(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Bond Basis: " + FormatUtil.FormatDouble (bondRVMeasures.bondBasis(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Convexity: " + FormatUtil.FormatDouble (bondRVMeasures.convexity(), 0, 2, 1000000.)
		);

		System.out.println (
			prefix + "Credit Basis: " + FormatUtil.FormatDouble (bondRVMeasures.creditBasis(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Discount Margin: " +
				FormatUtil.FormatDouble (bondRVMeasures.discountMargin(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "G Spread: " + FormatUtil.FormatDouble (bondRVMeasures.gSpread(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "I Spread: " + FormatUtil.FormatDouble (bondRVMeasures.iSpread(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Macaulay Duration: " +
				FormatUtil.FormatDouble (bondRVMeasures.macaulayDuration(), 0, 2, 1.)
		);

		System.out.println (
			prefix + "Modified Duration: " +
				FormatUtil.FormatDouble (bondRVMeasures.modifiedDuration(), 0, 2, 10000.)
		);

		System.out.println (
			prefix + "OAS: " + FormatUtil.FormatDouble (bondRVMeasures.oas(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "PECS: " + FormatUtil.FormatDouble (bondRVMeasures.pecs(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Price: " + FormatUtil.FormatDouble (bondRVMeasures.price(), 0, 3, 100.)
		);

		System.out.println (
			prefix + "TSY Spread: " + FormatUtil.FormatDouble (bondRVMeasures.tsySpread(), 0, 0, 10000.)
		);

		WorkoutInfo workoutInfo = bondRVMeasures.wi();

		try {
			System.out.println (prefix + "Workout Date: " + new JulianDate (workoutInfo.date()));
		} catch (Exception e) {
			e.printStackTrace();
		}

		System.out.println (prefix + "Workout Factor: " + workoutInfo.factor());

		System.out.println (prefix + "Workout Type: " + workoutInfo.type());

		System.out.println (
			prefix + "Workout Yield: " + FormatUtil.FormatDouble (workoutInfo.yield(), 0, 3, 100.)
		);

		System.out.println (
			prefix + "Yield01: " + FormatUtil.FormatDouble (bondRVMeasures.yield01(), 0, 2, 10000.)
		);

		System.out.println (
			prefix + "Yield Basis: " + FormatUtil.FormatDouble (bondRVMeasures.bondBasis(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Yield Spread: " + FormatUtil.FormatDouble (bondRVMeasures.bondBasis(), 0, 0, 10000.)
		);

		System.out.println (
			prefix + "Z Spread: " + FormatUtil.FormatDouble (bondRVMeasures.zSpread(), 0, 0, 10000.)
		);

		return true;
	}

	private static final void BondRVMeasuresSample()
		throws Exception
	{
		JulianDate curveDate = DateUtil.CreateFromYMD (2013, 6, 27);

		JulianDate settleDate = DateUtil.CreateFromYMD (2013, 7, 1);

		String[] cashTenorArray =
		{
			"3M"
		};
		double[] cashRateArray =
		{
			0.00276
		};
		String[] irsTenorArray =
		{
			"1Y",
			"2Y",
			"3Y",
			"4Y",
			"5Y",
			"6Y",
			"7Y",
			"8Y",
			"9Y",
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
		double[] irsRateArray =
		{
			0.00367,
			0.00533,
			0.00843,
			0.01238,
			0.01609,
			0.01926,
			0.02191,
			0.02406,
			0.02588,
			0.02741,
			0.02870,
			0.02982,
			0.03208,
			0.03372,
			0.03445,
			0.03484,
			0.03501,
			0.03484
		};
		String[] treasuryTenorArray =
		{
			 "1Y",
			 "2Y",
			 "3Y",
			 "5Y",
			 "7Y",
			"10Y",
			"30Y"
		};
		final double[] treasuryCouponArray =
		{
			0.0000,
			0.00375,
			0.00500,
			0.01000,
			0.01375,
			0.01375,
			0.02875
		};
		double[] treasuryYieldArray =
		{
			0.00160,
			0.00397,
			0.00696,
			0.01421,
			0.01955,
			0.02529,
			0.03568
		};

		MergedDiscountForwardCurve discountCurve = BuildRatesCurveFromInstruments (
			curveDate,
			cashTenorArray,
			cashRateArray,
			irsTenorArray,
			irsRateArray,
			0.,
			"USD"
		);

		BondComponent bond = BondBuilder.CreateSimpleFixed (	// Simple Fixed Rate Bond
			"TEST",												// Name
			"USD",												// Currency
			"",													// Credit Curve - Empty for now
			0.0875,												// Bond Coupon
			2, 													// Frequency
			"30/360",											// Day Count
			DateUtil.CreateFromYMD (2010, 3, 17), 				// Effective
			DateUtil.CreateFromYMD (2015, 4, 1),				// Maturity
			null,												// Principal Schedule
			null
		);

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer = MarketParamsBuilder.Create (
			discountCurve,
			BuildOnTheRunGovvieCurve (
				curveDate,
				OTRTreasurySet (curveDate, treasuryTenorArray, treasuryCouponArray),
				treasuryYieldArray
			),
			null,
			null,
			null,
			MakeTSYQuotes (
				treasuryTenorArray,
				treasuryYieldArray
			),
			null
		);

		ValuationParams valuationParams =
			ValuationParams.Spot (settleDate, 0, "", Convention.DATE_ROLL_ACTUAL);

		double price = 1.1025;

		WorkoutInfo workoutInfo =
			bond.exerciseYieldFromPrice (valuationParams, curveSurfaceQuoteContainer, null, price);

		PrintRVMeasures (
			"\tBase: ",
			bond.standardMeasures (
				valuationParams,
				null,
				curveSurfaceQuoteContainer,
				null,
				workoutInfo,
				price
			)
		);

		curveSurfaceQuoteContainer.setFundingState (
			BuildRatesCurveFromInstruments (
				curveDate,
				cashTenorArray,
				cashRateArray,
				irsTenorArray,
				irsRateArray,
				0.0001,
				"USD"
			)
		);

		PrintRVMeasures (
			"\tBumped: ",
			bond.standardMeasures (
				valuationParams,
				null,
				curveSurfaceQuoteContainer,
				null,
				workoutInfo,
				price
			)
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
		final String argumentArray[])
		throws Exception
	{
		// String strConfig = "c:\\Lakshmi\\BondAnal\\Config.xml";

		EnvManager.InitEnv ("", true);

		BondRVMeasuresSample();

		EnvManager.TerminateEnv();
	}
}
