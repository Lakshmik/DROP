
package org.drip.sample.bond;

/*
 * Credit Product imports
 */

import org.drip.analytics.cashflow.*;
import org.drip.analytics.date.*;
import org.drip.analytics.daycount.Convention;
import org.drip.analytics.support.*;
import org.drip.market.otc.*;
import org.drip.numerical.common.*;
import org.drip.param.definition.*;
import org.drip.param.market.CurveSurfaceQuoteContainer;
import org.drip.param.pricer.CreditPricerParams;
import org.drip.param.quote.*;
import org.drip.param.valuation.*;
import org.drip.product.params.*;
import org.drip.product.rates.*;
import org.drip.product.definition.*;
import org.drip.product.govvie.TreasuryComponent;
import org.drip.param.creator.*;
import org.drip.product.creator.*;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.service.template.TreasuryBuilder;
import org.drip.state.creator.*;
import org.drip.state.credit.CreditCurve;
import org.drip.state.discount.MergedDiscountForwardCurve;
import org.drip.state.govvie.GovvieCurve;
import org.drip.state.identifier.ForwardLabel;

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
 * Copyright (C) 2014 Lakshmi Krishnamurthy
 * Copyright (C) 2013 Lakshmi Krishnamurthy
 * Copyright (C) 2012 Lakshmi Krishnamurthy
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
 * <i>CoreCashFlowMeasures</i> contains a demo of the Bond Core Measures and the Cash Flow Sample. It
 * 	generates the Core and the RV measures for essentially the same bond (with identical cash flows)
 * 	constructed in three different ways:
 * 
 * <br><br>
 *  <ul>
 *  	<li>
 * 			As a fixed rate bond.
 *  	</li>
 *  	<li>
 * 			As a floater.
 *  	</li>
 *  	<li>
 * 			As a bond constructed from a set of custom coupon and principal flows.
 *  	</li>
 *  </ul>
 * <br><br>
 * 
 *	It shows these measures reconcile where they should.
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

public class CoreCashFlowMeasures
{
	private static final String FIELD_SEPARATOR = "    ";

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
		int instrumentCount = cashTenorArray.length + irsRateArray.length;
		int dateArray[] = new int[instrumentCount];
		double rateArray[] = new double[instrumentCount];
		double calibrationValueArray[] = new double[instrumentCount];
		String calibrationMeasureArray[] = new String[instrumentCount];
		CalibratableComponent calibratableComponentArray[] = new CalibratableComponent[instrumentCount];

		JulianDate cashEffectiveDate = startDate.addBusDays (1, currency);

		for (int cashIndex = 0; cashIndex < cashTenorArray.length; ++cashIndex) {
			rateArray[cashIndex] = Double.NaN;
			calibrationMeasureArray[cashIndex] = "Rate";
			calibrationValueArray[cashIndex] = cashRateArray[cashIndex] + bump;

			calibratableComponentArray[cashIndex] = SingleStreamComponentBuilder.Deposit (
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

			calibratableComponentArray[irsIndex + cashTenorArray.length] = OTCIRS (
				irsEffectiveDate,
				currency,
				irsTenorArray[irsIndex],
				0.
			);
		}

		return ScenarioDiscountCurveBuilder.NonlinearBuild (
			startDate,
			currency,
			calibratableComponentArray,
			calibrationValueArray,
			calibrationMeasureArray,
			null
		);
	}

	private static final TreasuryComponent Treasury (
		final String name,
		final double coupon,
		final JulianDate date,
		final String tenor)
		throws Exception
	{
		return TreasuryBuilder.FromCode ("UST", date, date.addTenor (tenor), coupon);
	}

	private static final TreasuryComponent[] OTRTreasurySet (
		final JulianDate date,
		final String[] tenorArray,
		final double[] couponArray)
		throws Exception
	{
		TreasuryComponent treasuryComponentArray[] = new TreasuryComponent[tenorArray.length];

		for (int tenorIndex = 0; tenorIndex < tenorArray.length; ++tenorIndex) {
			treasuryComponentArray[tenorIndex] = Treasury (
				"TSY" + tenorArray[tenorIndex] + "ON",
				couponArray[tenorIndex],
				date,
				tenorArray[tenorIndex]
			);
		}

		return treasuryComponentArray;
	}

	private static final void AccumulateBondMarketQuote (
		final CurveSurfaceQuoteContainer curveSurfaceQuoteContainer,
		final String[] onTheRunCodeArray,
		final double[] yieldArray)
		throws Exception
	{
		for (int onTheRunCodeIndex = 0; onTheRunCodeIndex < onTheRunCodeArray.length; ++onTheRunCodeIndex) {
			ProductMultiMeasure productMultiMeasure = new ProductMultiMeasure();

			productMultiMeasure.addQuote (
				"Yield",
				new MultiSided ("mid", yieldArray[onTheRunCodeIndex]),
				true
			);

			curveSurfaceQuoteContainer.setProductQuote (
				onTheRunCodeArray[onTheRunCodeIndex],
				productMultiMeasure
			);
		}
	}

	private static final GovvieCurve BuildOnTheRunGovvieCurve (
		final JulianDate date,
		final TreasuryComponent[] treasuryComponentArray,
		final double[] yieldArray)
		throws Exception
	{
		return ScenarioGovvieCurveBuilder.CubicPolyShapePreserver (
			"UST",
			"UST",
			treasuryComponentArray[0].currency(),
			date.julian(),
			treasuryComponentArray,
			yieldArray,
			"Yield"
		);
	}

	private static final MergedDiscountForwardCurve MakeDiscountCurve (
		final JulianDate curveDate)
		throws Exception
	{
		String[] cashTenorArray =
		{
		};
		double[] cashRateArray =
		{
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

		return BuildRatesCurveFromInstruments (
			curveDate,
			cashTenorArray,
			cashRateArray,
			irsTenorArray,
			irsRateArray,
			0.,
			"USD"
		);
	}

	private static final Array2D MakeFSPrincipal()
		throws Exception
	{
		double[] dateArray = new double[5];
		double[] factorArray =
		{
			1.,
			1.,
			1.,
			1.,
			1.
		};
		// double[] factorArray = new double[] {1., 0.9, 0.8, 0.7, 0.6};

		JulianDate eosStartDate = DateUtil.CreateFromYMD (2018, 9, 11).addDays (2);

		for (int eosIndex = 0; eosIndex < 5; ++eosIndex) {
			dateArray[eosIndex] = eosStartDate.addYears (eosIndex + 2).julian();
		}

		return Array2D.FromArray (dateArray, factorArray);
	}

	private static final Array2D MakeFSCoupon()
		throws Exception
	{
		double[] dateArray = new double[5];
		double[] factorArray =
		{
			1.,
			1.,
			1.,
			1.,
			1.
		};
		// double[] factorArray = new double[] {1., 0.9, 0.8, 0.7, 0.6};

		JulianDate couponScheduleStartDate = DateUtil.CreateFromYMD (2018, 9, 11).addDays (2);

		for (int couponScheduleIndex = 0; couponScheduleIndex < 5; ++couponScheduleIndex) {
			dateArray[couponScheduleIndex] =
				couponScheduleStartDate.addYears (couponScheduleIndex + 2).julian();
		}

		return Array2D.FromArray (dateArray, factorArray);
	}

	private static final Bond CreateCustomBond (
		final String name,
		final String creditCurve,
		final int bondType)
		throws Exception
	{
		BondProduct bond = null;
		boolean eosOn = false;
		boolean eosAmerican = false;

		if (BondBuilder.BOND_TYPE_SIMPLE_FLOATER == bondType)
			bond = BondBuilder.CreateSimpleFloater ( 	// Simple Floating Rate Bond
				name,								 	// Name
				"USD",								 	// Currency
				"USD-6M", 							 	// Rate Index
				creditCurve, 						 	// Credit Curve
				0.01,								 	// Floating Spread
				2,									 	// Coupon Frequency
				"30/360",							 	// Day Count
				DateUtil.CreateFromYMD (2008, 9, 21), 	// Effective
				DateUtil.CreateFromYMD (2023, 9, 20),	// Maturity
				MakeFSPrincipal(),						// Principal Schedule
				MakeFSCoupon()							// Coupon Schedule
			);
		else if (BondBuilder.BOND_TYPE_SIMPLE_FIXED == bondType)
			bond = BondBuilder.CreateSimpleFixed (		// Simple Fixed Rate Bond
				name,									// Name
				"USD",									// Currency
				creditCurve, 							// Credit Curve
				0.05,									// Bond Coupon
				2,										// Coupon Frequency
				"30/360",								// Day Count
				DateUtil.CreateFromYMD (2008, 9, 21), 	// Effective
				DateUtil.CreateFromYMD (2023, 9, 20),	// Maturity
				MakeFSPrincipal(),						// Principal Schedule
				MakeFSCoupon()							// Coupon Schedule
			);
		else if (BondBuilder.BOND_TYPE_SIMPLE_FROM_CF == bondType) {
				// Bond from custom coupon and principal flows
			final int NUM_CF_ENTRIES = 30;
			double[] couponAmountArray = new double[NUM_CF_ENTRIES];
			JulianDate[] dateArray = new JulianDate[NUM_CF_ENTRIES];
			double[] principalAmountArray = new double[NUM_CF_ENTRIES];

			JulianDate effectiveDate = DateUtil.CreateFromYMD (2008, 9, 20);

			for (int dateIndex = 0; dateIndex < NUM_CF_ENTRIES; ++dateIndex) {
				dateArray[dateIndex] = effectiveDate.addMonths (6 * (dateIndex + 1));

				principalAmountArray[dateIndex] = 1.;
				couponAmountArray[dateIndex] = 0.05;
			}

			bond = BondBuilder.CreateBondFromCF (
				name,				    // Name
				effectiveDate,			// Effective
				"USD",					// Currency
				creditCurve, 			// Credit Curve
				"30/360",				// Day Count
				1.,						// Initial Notional
				0.05,					// Coupon Rate
				2,						// Frequency
				dateArray,				// Array of dates
				couponAmountArray,		// Array of coupon amount
				principalAmountArray,	// Array of principal amount
				false					// Principal is an outstanding notional
			);
		}

		if (eosOn) {
			int[] dateArray = new int[5];
			double[] putPriceArray = new double[5];
			double[] callPriceArray = new double[5];
			EmbeddedOptionSchedule putSchedule = null;
			EmbeddedOptionSchedule callSchedule = null;

			JulianDate eosStartDate = DateUtil.CreateFromYMD (2018, 9, 11).addDays (2);

			for (int dateIndex = 0; dateIndex < 5; ++dateIndex) {
				putPriceArray[dateIndex] = 0.9;
				callPriceArray[dateIndex] = 1.0;

				dateArray[dateIndex] = eosStartDate.addYears (dateIndex + 2).julian();
			}

			if (eosAmerican) { // Creation of the American call and put schedule
				callSchedule = EmbeddedOptionSchedule.FromAmerican (
					DateUtil.CreateFromYMD (2018, 9, 11).julian() + 1,
					dateArray,
					callPriceArray,
					false,
					30,
					false,
					Double.NaN,
					"",
					Double.NaN
				);

				putSchedule = EmbeddedOptionSchedule.FromAmerican (
					DateUtil.CreateFromYMD (2018, 9, 11).julian(),
					dateArray,
					putPriceArray,
					true,
					30,
					false,
					Double.NaN,
					"",
					Double.NaN
				);
			} else { // Creation of the European call and put schedule
				callSchedule = new EmbeddedOptionSchedule (
					dateArray,
					callPriceArray,
					false,
					30,
					false,
					Double.NaN,
					"",
					Double.NaN
				);

				putSchedule = new EmbeddedOptionSchedule (
					dateArray,
					putPriceArray,
					true,
					30,
					false,
					Double.NaN,
					"",
					Double.NaN
				);
			}

			bond.setEmbeddedCallSchedule (callSchedule);

			bond.setEmbeddedPutSchedule (putSchedule);
		}

		return (Bond) bond;
	}

	private static final void CustomBondAPISample()
		throws Exception
	{
		String creditCurveName = "CC";
		Bond[] bondArray = new Bond[3];

		bondArray[0] = CreateCustomBond ("CustomFixed", creditCurveName, BondBuilder.BOND_TYPE_SIMPLE_FIXED);

		bondArray[1] = CreateCustomBond ("CustomFRN", creditCurveName, BondBuilder.BOND_TYPE_SIMPLE_FLOATER);

		bondArray[2] = CreateCustomBond (
			"CustomBondFromCF",
			creditCurveName,
			BondBuilder.BOND_TYPE_SIMPLE_FROM_CF
		);

		MergedDiscountForwardCurve discountCurve = MakeDiscountCurve (DateUtil.CreateFromYMD (2018, 9, 11));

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

		TreasuryComponent[] treasuryComponentArray = OTRTreasurySet (
			DateUtil.CreateFromYMD (2018, 9, 11),
			treasuryTenorArray,
			treasuryCouponArray
		);

		GovvieCurve govvieCurve = BuildOnTheRunGovvieCurve (
			DateUtil.CreateFromYMD (2018, 9, 11),
			treasuryComponentArray,
			treasuryYieldArray
		);

		CreditCurve creditCurve = ScenarioCreditCurveBuilder.FlatHazard (
			DateUtil.CreateFromYMD (2018, 9, 11).julian(),
			creditCurveName,
			"USD",
			0.01,
			0.4
		);

		for (int bondIndex = 0; bondIndex < bondArray.length; ++bondIndex) {
			System.out.println ("\nBOND #" + bondIndex + "; " + bondArray[bondIndex].name());

			System.out.println ("\t--------------------------");

			System.out.println ("\t--------------------------");

			System.out.println (
				"\n\tAcc Start     Acc End     Pay Date      Cpn DCF       Pay01       Surv01"
			);

			System.out.println (
				"\t---------    ---------    ---------    ---------    ---------    --------"
			);

			for (CompositePeriod period : bondArray[bondIndex].couponPeriods()) {
				int periodPayDate = period.payDate();

				System.out.println (
					DateUtil.YYYYMMDD (period.startDate()) + FIELD_SEPARATOR +
					DateUtil.YYYYMMDD (period.endDate()) + FIELD_SEPARATOR +
					DateUtil.YYYYMMDD (periodPayDate) + FIELD_SEPARATOR +
					FormatUtil.FormatDouble (period.couponDCF(), 1, 4, 1.) + FIELD_SEPARATOR +
					FormatUtil.FormatDouble (discountCurve.df (periodPayDate), 1, 4, 1.) + FIELD_SEPARATOR +
					FormatUtil.FormatDouble (creditCurve.survival (periodPayDate), 1, 4, 1.)
				);
			}

			CurveSurfaceQuoteContainer curveSurfaceQuoteContainer = MarketParamsBuilder.Create (
				discountCurve,		// Discount curve
				govvieCurve,		// TSY Discount Curve (Includes Optional EDSF if available, or BILLS etc)
				creditCurve,		// Credit Curve
				null,				// TSY quotes
				null,				// BOND ID
				null,				// Bond market quote
				Helper.CreateFixingsObject (
					bondArray[bondIndex],
					DateUtil.CreateFromYMD (2018, 9, 11),
					0.04			// Fixings
				)
			);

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

			ValuationParams valuationParams = ValuationParams.Spot (
				DateUtil.CreateFromYMD (2018, 9, 11),
				0,
				"",
				Convention.DATE_ROLL_ACTUAL
			);

			ProductQuote productQuote = QuoteBuilder.CreateProductQuote();

			productQuote.addQuote ("Yield", QuoteBuilder.CreateQuote ("mid", 0.05, Double.NaN), true);

			curveSurfaceQuoteContainer.setProductQuote (bondArray[bondIndex].name(), productQuote);

			System.out.println (
				"\n\tPrice From Yield: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].priceFromYield (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						0.03
					),
					1,
					3,
					100.
				)
			);

			WorkoutInfo workoutInfo = bondArray[bondIndex].exerciseYieldFromPrice (
				valuationParams,
				curveSurfaceQuoteContainer,
				null,
				bondArray[bondIndex].priceFromYield (valuationParams, curveSurfaceQuoteContainer, null, 0.03)
			);

			int workoutDate = workoutInfo.date();

			double workoutFactor = workoutInfo.factor();

			System.out.println ("\tWorkout Date: " + DateUtil.YYYYMMDD (workoutDate));

			System.out.println ("\tWorkout Factor: " + workoutFactor);

			System.out.println (
				"\tWorkout Yield: " + FormatUtil.FormatDouble (workoutInfo.yield(), 1, 2, 100.)
			);

			System.out.println (
				"\tWorkout Yield From Price: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].yieldFromPrice (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						1.
					),
					1,
					2,
					100.
				)
			);

			if (!bondArray[bondIndex].isFloater()) {
				System.out.println (
					"\tZ Spread From Price: " + FormatUtil.FormatDouble (
						bondArray[bondIndex].zSpreadFromPrice (
							valuationParams,
							curveSurfaceQuoteContainer,
							null,
							workoutDate,
							workoutFactor,
							1.
						),
						1,
						0,
						10000.
					)
				);

				System.out.println (
					"\tOAS From Price: " + FormatUtil.FormatDouble (
						bondArray[bondIndex].oasFromPrice (
							valuationParams,
							curveSurfaceQuoteContainer,
							null,
							workoutDate,
							workoutFactor,
							1.
						),
						1,
						0,
						10000.
					)
				);
			} else {
				System.out.println (
					"\tDiscount Margin From Price: " + FormatUtil.FormatDouble (
						bondArray[bondIndex].discountMarginFromPrice (
							valuationParams,
							curveSurfaceQuoteContainer,
							null,
							workoutDate,
							workoutFactor,
							1.
						),
						1,
						0,
						10000.
					)
				);
			}

			System.out.println (
				"\tI Spread From Price: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].iSpreadFromPrice (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						1.
					),
					1,
					0,
					10000.
				)
			);

			double treasurySpread = Double.NaN;

			System.out.println (
				"\tTSY Spread From Price: " + FormatUtil.FormatDouble (
					treasurySpread = bondArray[bondIndex].tsySpreadFromPrice (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						1.
					),
					1,
					0,
					10000.
				)
			);

			System.out.println (
				"\tASW From Price: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].aswFromPrice (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						1.
					),
					1,
					0,
					10000.
				)
			);

			System.out.println (
				"\tCredit Basis From Price: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].creditBasisFromPrice (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						1.
					),
					1,
					0,
					10000.
				)
			);

			System.out.println (
				"\tPrice From TSY Spread: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].priceFromTSYSpread (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						treasurySpread
					),
					1,
					0,
					100.
				)
			);

			System.out.println (
				"\tYield From TSY Spread: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].yieldFromTSYSpread (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						treasurySpread
					),
					1,
					0,
					100.
				)
			);

			System.out.println (
				"\tASW From TSY Spread: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].aswFromTSYSpread (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						treasurySpread
					),
					1,
					0,
					10000.
				)
			);

			System.out.println (
				"\tCredit Basis From TSY Spread: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].creditBasisFromTSYSpread (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						treasurySpread
					),
					1,
					0,
					10000.
				)
			);

			System.out.println (
				"\tTheoretical Price: " + FormatUtil.FormatDouble (
					bondArray[bondIndex].priceFromCreditBasis (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						workoutDate,
						workoutFactor,
						0.
					),
					1,
					2,
					100.
				)
			);
		}
	}

	private static void BondCDSCurveCalibration()
		throws Exception
	{
		Bond bond = BondBuilder.CreateSimpleFixed (
			"CCCalibBond",
			"USD",
			"CC",
			0.05,
			2,
			"30/360",
			DateUtil.CreateFromYMD (2008, 9, 21),
			DateUtil.CreateFromYMD (2023, 9, 20),
			null,
			null
		);

		JulianDate spotDate = DateUtil.CreateFromYMD (2018, 9, 11);

		MergedDiscountForwardCurve discountCurve =
			ScenarioDiscountCurveBuilder.ExponentiallyCompoundedFlatRate (spotDate, "USD", 0.04);

		CreditCurve creditCurve =
			ScenarioCreditCurveBuilder.FlatHazard (spotDate.julian(), "CC", "USD", 0.01, 0.4);

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer =
			MarketParamsBuilder.Create (discountCurve, null, null, creditCurve, null, null, null, null);

		ValuationParams valuationParams =
			ValuationParams.Spot (spotDate, 0, "USD", Convention.DATE_ROLL_ACTUAL);

		double theoreticalPrice = bond.priceFromCreditBasis (
			valuationParams,
			curveSurfaceQuoteContainer,
			null,
			bond.maturityDate().julian(),
			1.,
			0.01
		);


		System.out.println ("Credit Price From DC and CC: " + theoreticalPrice);

		CreditDefaultSwap cds =
			CDSBuilder.CreateCDS (spotDate, spotDate.addTenor ("5Y"), 0.1, "USD", 0.40, "CC", "USD", true);

		CalibratableComponent[] calibrationInstrumentArray =
		{
			cds,
			bond
		};

		String[] calibrationMeasureArray =
		{
			"FairPremium",
			"FairPrice"
		};

		double[] quoteArray =
		{
			100.,
			theoreticalPrice
		};

		CreditCurve calibrationCreditCurve = ScenarioCreditCurveBuilder.Custom (
			"CC", 							// Name
			spotDate, 						// Date
			calibrationInstrumentArray,		// Calibration instruments
			discountCurve,					// Discount Curve
			quoteArray,						// Component Quotes
			calibrationMeasureArray,		// Calibration Measures
			0.40,							// Recovery
			false							// Calibration is not flat
		);

		System.out.println (
			"Surv (2021, 1, 14): " + calibrationCreditCurve.survival (DateUtil.CreateFromYMD (2021, 1, 14))
		);

		CurveSurfaceQuoteContainer calibrationCurveSurfaceQuoteContainer = MarketParamsBuilder.Create (
			discountCurve,
			null,
			null,
			calibrationCreditCurve,
			null,
			null,
			null,
			null
		);

		System.out.println (
			cds.primaryCode() + " => " + cds.measureValue (
				valuationParams,
				CreditPricerParams.Standard(),
				calibrationCurveSurfaceQuoteContainer,
				null,
				"FairPremium"
			)
		);

		System.out.println (
			bond.primaryCode() + " => " + bond.priceFromCreditBasis (
				valuationParams,
				calibrationCurveSurfaceQuoteContainer,
				null,
				bond.maturityDate().julian(),
				1.,
				0.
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

		CustomBondAPISample();

		BondCDSCurveCalibration();

		EnvManager.TerminateEnv();
	}
}
