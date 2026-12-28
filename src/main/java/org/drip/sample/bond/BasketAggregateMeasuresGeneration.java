
package org.drip.sample.bond;

import org.drip.analytics.date.*;
import org.drip.analytics.daycount.Convention;
import org.drip.analytics.support.*;
import org.drip.numerical.common.*;
import org.drip.param.market.CurveSurfaceQuoteContainer;
import org.drip.param.period.*;
import org.drip.param.pricer.CreditPricerParams;
import org.drip.param.valuation.*;
import org.drip.product.creator.*;
import org.drip.product.credit.*;
import org.drip.product.definition.*;
import org.drip.product.govvie.TreasuryComponent;
import org.drip.product.rates.*;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.service.template.TreasuryBuilder;
import org.drip.state.creator.ScenarioDiscountCurveBuilder;
import org.drip.state.creator.ScenarioGovvieCurveBuilder;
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
 * <i>BasketAggregateMeasuresGeneration</i> contains a demo of the bond basket Measure generation Sample. It
 * 	shows the following:
 *  
 * <br><br>
 * 	<ul>
 * 		<li>
 * 			Build the IR Curve from the Rates' instruments.
 * 		</li>
 * 		<li>
 * 			Build the Component Credit Curve from the CDS instruments.
 * 		</li>
 * 		<li>
 * 			Create the basket market parameters and add the named discount curve and the credit curves to it.
 * 		</li>
 * 		<li>
 * 			Create the bond basket from the component bonds and their weights.
 * 		</li>
 * 		<li>
 * 			Construct the Valuation and the Pricing Parameters.
 * 		</li>
 * 		<li>
 * 			Generate the bond basket measures from the valuation, the pricer, and the market parameters.
 * 		</li>
 * 	</ul>
 * <br><br>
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

public class BasketAggregateMeasuresGeneration
{

	private static final FixFloatComponent IRS (
		final JulianDate effectiveDate,
		final String currency,
		final String maturityTenor,
		final double coupon)
		throws Exception
	{
		FixFloatComponent irs = new FixFloatComponent (
			new Stream (
				CompositePeriodBuilder.FixedCompositeUnit (
					CompositePeriodBuilder.RegularEdgeDates (effectiveDate, "6M", maturityTenor, null),
					new CompositePeriodSetting (2, "6M", currency, null, 1., null, null, null, null),
					new UnitCouponAccrualSetting (
						2,
						"Act/360",
						false,
						"Act/360",
						false,
						currency,
						true,
						CompositePeriodBuilder.ACCRUAL_COMPOUNDING_RULE_GEOMETRIC
					),
					new ComposableFixedUnitSetting (
						"6M",
						CompositePeriodBuilder.EDGE_DATE_SEQUENCE_REGULAR,
						null,
						coupon,
						0.,
						currency
					)
				)
			),
			new Stream (
				CompositePeriodBuilder.FloatingCompositeUnit (
					CompositePeriodBuilder.RegularEdgeDates (effectiveDate, "3M", maturityTenor, null),
					new CompositePeriodSetting (4, "3M", currency, null, 1., null, null, null, null),
					new ComposableFloatingUnitSetting (
						"3M",
						CompositePeriodBuilder.EDGE_DATE_SEQUENCE_REGULAR,
						null,
						ForwardLabel.Create (currency, "3M"),
						CompositePeriodBuilder.REFERENCE_PERIOD_IN_ADVANCE,
						0.
					)
				)
			),
			new CashSettleParams (0, currency, 0)
		);

		irs.setPrimaryCode ("IRS." + maturityTenor + "." + currency);

		return irs;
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
		CalibratableComponent calibrationComponentArray[] = new CalibratableComponent[instrumentCount];

		JulianDate effectiveCashDate = startDate.addBusDays (1, currency);

		for (int cashTenorIndex = 0; cashTenorIndex < cashTenorArray.length; ++cashTenorIndex) {
			rateArray[cashTenorIndex] = Double.NaN;
			calibrationMeasureArray[cashTenorIndex] = "Rate";
			calibrationValueArray[cashTenorIndex] = cashRateArray[cashTenorIndex] + bump;

			calibrationComponentArray[cashTenorIndex] = SingleStreamComponentBuilder.Deposit (
				effectiveCashDate,
				new JulianDate (
					dateArray[cashTenorIndex] =
						effectiveCashDate.addTenor (cashTenorArray[cashTenorIndex]).julian()
				),
				ForwardLabel.Create (
					currency,
					cashTenorArray[cashTenorIndex]
				)
			);
		}

		JulianDate irsEffectiveDate = startDate.addBusDays (2, currency);

		for (int irsIndex = 0; irsIndex < irsTenorArray.length; ++irsIndex) {
			rateArray[irsIndex + cashTenorArray.length] = Double.NaN;
			calibrationMeasureArray[irsIndex + cashTenorArray.length] = "Rate";
			calibrationValueArray[irsIndex + cashTenorArray.length] = irsRateArray[irsIndex] + bump;

			dateArray[irsIndex + cashTenorArray.length] =
				irsEffectiveDate.addTenor (irsTenorArray[irsIndex]).julian();

			calibrationComponentArray[irsIndex + cashTenorArray.length] =
				IRS (irsEffectiveDate, currency, irsTenorArray[irsIndex], 0.);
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

	private static final TreasuryComponent Treasury (
		final String name,
		final double coupon,
		final JulianDate date,
		final String tenor)
		throws Exception
	{
		return TreasuryBuilder.FromCode ("UST", date, date.addTenor (tenor), coupon);
	}

	private static final Bond[] CreateOnTheRunTSYBondSet (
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

	private static final GovvieCurve BuildOnTheRunTSYDiscountCurve (
		final JulianDate date,
		final Bond[] treasuryComponentArray,
		final double[] treasuryYieldArray)
		throws Exception
	{
		return ScenarioGovvieCurveBuilder.CubicPolyShapePreserver (
			"UST",
			"UST",
			treasuryComponentArray[0].currency(),
			date.julian(),
			treasuryComponentArray,
			treasuryYieldArray,
			"Yield"
		);
	}

	private static final Array2D MakeFSPrincipal()
		throws Exception
	{
		double[] dateArray = new double[5];
		double[] factorArray = new double[]
		{
			1.,
			1.,
			1.,
			1.,
			1.
		};
		// double[] factorArray = new double[] {1., 0.9, 0.8, 0.7, 0.6};

		JulianDate scheduleStartDate = DateUtil.Today().addDays (2);

		for (int scheduleIndex = 0; scheduleIndex < 5; ++scheduleIndex) {
			dateArray[scheduleIndex] = scheduleStartDate.addYears (scheduleIndex + 2).julian();
		}

		return Array2D.FromArray (dateArray, factorArray);
	}

	private static final Array2D MakeFSCoupon()
		throws Exception
	{
		double[] dateArray = new double[5];
		double[] factorArray = new double[]
		{
			1.,
			1.,
			1.,
			1.,
			1.
		};
		// double[] factorArray = new double[] {1., 0.9, 0.8, 0.7, 0.6};

		JulianDate scheduleStartDate = DateUtil.Today().addDays (2);

		for (int scheduleIndex = 0; scheduleIndex < 5; ++scheduleIndex) {
			dateArray[scheduleIndex] = scheduleStartDate.addYears (scheduleIndex + 2).julian();
		}

		return Array2D.FromArray (dateArray, factorArray);
	}

	private static final void BasketBondAPISample()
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
			0.00000,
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

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer = new CurveSurfaceQuoteContainer();

		curveSurfaceQuoteContainer.setFundingState (
			BuildRatesCurveFromInstruments (
				curveDate,
				cashTenorArray,
				cashRateArray,
				irsTenorArray,
				irsRateArray,
				0.,
				"USD"
			)
		);

		curveSurfaceQuoteContainer.setGovvieState (
			BuildOnTheRunTSYDiscountCurve (
				curveDate,
				CreateOnTheRunTSYBondSet (curveDate, treasuryTenorArray, treasuryCouponArray),
				treasuryYieldArray
			)
		);

		CaseInsensitiveTreeMap<Double> bondBasketResultMap = new BondBasket (
			"TurtlePower",
			new Bond[]
			{
				BondBuilder.CreateSimpleFixed (
		            "TEST1", 
		            "USD",
		            "",
		            0.09,
		            2,
		            "30/360",
		            DateUtil.CreateFromYMD (2011, 2, 23),
		            DateUtil.CreateFromYMD (2021, 3, 1),
		            null,
		            null
				),
				BondBuilder.CreateSimpleFixed (
		            "TEST2",
		            "USD",
		            "",
		            0.09,
		            2,
		            "30/360",
		            DateUtil.CreateFromYMD (2011, 2, 23),
		            DateUtil.CreateFromYMD (2021, 3, 1),
		            null,
		            null
				),
				BondBuilder.CreateSimpleFixed (
		            "TEST3",
		            "USD",
		            "",
		            0.09,
		            2,
		            "30/360",
		            DateUtil.CreateFromYMD (2011, 2, 23),
		            DateUtil.CreateFromYMD (2021, 3, 1),
		            null,
		            null
				),
				BondBuilder.CreateSimpleFloater (
					"FLOATER1",
					"USD",
					"USD-6M",
		            "",
		            0.01,
					2,
					"30/360",
					DateUtil.CreateFromYMD (2008, 9, 21),
					DateUtil.CreateFromYMD (2023, 9, 20),
					MakeFSPrincipal(),
					MakeFSCoupon()
				)
			},
			new double[]
			{
				0.1,
				0.2,
				0.3,
				0.4
			}
		).value (
			ValuationParams.Spot (settleDate, 0, "USD", Convention.DATE_ROLL_ACTUAL),
			new CreditPricerParams (7, null, false, CreditPricerParams.PERIOD_DISCRETIZATION_FULL_COUPON),
			curveSurfaceQuoteContainer,
			null
		);

		System.out.println (
			"Clean Price:      " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("CleanPrice"), 0, 2, 100.)
		);

		System.out.println (
			"Fair Clean Price: " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("FairCleanPrice"), 0, 2, 100.)
		);

		System.out.println (
			"Fair Yield:       " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("FairYield"), 0, 2, 100.)
		);

		System.out.println (
			"Fair GSpread:     " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("FairGSpread"), 0, 0, 10000.)
		);

		System.out.println (
			"Fair ZSpread:     " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("FairZSpread"), 0, 0, 10000.)
		);

		System.out.println (
			"Fair ISpread:     " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("FairISpread"), 0, 0, 10000.)
		);

		System.out.println (
			"Fair Duration:    " +
				FormatUtil.FormatDouble (bondBasketResultMap.get ("FairDuration"), 0, 2, 10000.)
		);

		System.out.println (
			"Accrued:          " + FormatUtil.FormatDouble (bondBasketResultMap.get ("Accrued"), 1, 2, 100.)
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

		BasketBondAPISample();

		EnvManager.TerminateEnv();
	}
}
