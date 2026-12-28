
package org.drip.sample.bond;

import java.util.*;

import org.drip.analytics.cashflow.CompositePeriod;
import org.drip.analytics.date.*;
import org.drip.analytics.daycount.Convention;
import org.drip.analytics.support.Helper;
import org.drip.param.creator.MarketParamsBuilder;
import org.drip.param.market.CurveSurfaceQuoteContainer;
import org.drip.param.valuation.ValuationParams;
import org.drip.product.creator.BondBuilder;
import org.drip.product.definition.Bond;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.spline.basis.PolynomialFunctionSetParams;
import org.drip.spline.grid.OverlappingStretchSpan;
import org.drip.spline.params.*;
import org.drip.spline.stretch.*;
import org.drip.state.curve.DiscountFactorDiscountCurve;
import org.drip.state.discount.MergedDiscountForwardCurve;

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
 * <i>RegressionSplineCashCurve</i> demonstrates the Functionality behind the Regression Spline based OLS
 * 	best-fit Construction of a Cash Bond Discount Curve Based on Input Price/Yield.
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

public class RegressionSplineCashCurve
{

	static class CashFlowYieldDiscountFactor
	{
		double _cumulativeCashFlow = Double.NaN;
		double _discountedCumulativeCashFlow = Double.NaN;

		CashFlowYieldDiscountFactor (
			final double cashFlow,
			final double yieldDiscountFactor)
		{
			_discountedCumulativeCashFlow = (_cumulativeCashFlow = cashFlow) * yieldDiscountFactor;
		}

		void accumulate (
			final double cashFlow,
			final double yieldDiscountFactor)
		{
			_cumulativeCashFlow += cashFlow;
			_discountedCumulativeCashFlow += cashFlow * yieldDiscountFactor;
		}

		double cumulativeCashFlow()
		{
			return _cumulativeCashFlow;
		}

		double discountedCumulativeCashFlow()
		{
			return _discountedCumulativeCashFlow;
		}

		double weightedDiscountFactor()
		{
			return _discountedCumulativeCashFlow / _cumulativeCashFlow;
		}
	}

	private static final SegmentCustomBuilderControl PolynomialSplineSegmentBuilder()
		throws Exception
	{
		int ck = 2;
		int polynomialBasisCount = 4;

		return new SegmentCustomBuilderControl (
			MultiSegmentSequenceBuilder.BASIS_SPLINE_POLYNOMIAL,
			new PolynomialFunctionSetParams (polynomialBasisCount),
			new SegmentInelasticDesignControl (ck, null, null),
			null,
			null
		);
	}

	private static final Bond FixedCouponBond (
		final String name,
		final JulianDate effectiveDate,
		final JulianDate maturityDate,
		final double coupon,
		final String currency,
		final String dayCount,
		final int frequency)
		throws Exception
	{
		return BondBuilder.CreateSimpleFixed (
			name,
			currency,
			"",
			coupon,
			frequency,
			dayCount,
			effectiveDate,
			maturityDate,
			null,
			null
		);
	}

	private static final Bond[] CalibBondSet (
		final String currency,
		final String dayCount)
		throws Exception
	{
		return new Bond[]
		{
			FixedCouponBond (
				"MBONO  8.00  12/17/2015",
				DateUtil.CreateFromYMD (2006, DateUtil.JANUARY, 5),
				DateUtil.CreateFromYMD (2015, DateUtil.DECEMBER, 17),
				0.08,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  6.25  06/16/2016",
				DateUtil.CreateFromYMD (2011, DateUtil.JULY, 22),
				DateUtil.CreateFromYMD (2016, DateUtil.JUNE, 16),
				0.08,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  7.25  12/15/2016",
				DateUtil.CreateFromYMD (2007, DateUtil.FEBRUARY, 1),
				DateUtil.CreateFromYMD (2016, DateUtil.DECEMBER, 15),
				0.0725,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  5.00  06/15/2017",
				DateUtil.CreateFromYMD (2012, DateUtil.JULY, 19),
				DateUtil.CreateFromYMD (2017, DateUtil.JUNE, 15),
				0.0500,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  7.75  12/14/2017",
				DateUtil.CreateFromYMD (2008, DateUtil.JANUARY, 31),
				DateUtil.CreateFromYMD (2017, DateUtil.DECEMBER, 14),
				0.0775,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  4.75  06/14/2018",
				DateUtil.CreateFromYMD (2013, DateUtil.AUGUST, 30),
				DateUtil.CreateFromYMD (2018, DateUtil.JUNE, 14),
				0.0475,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  8.50  12/13/2018",
				DateUtil.CreateFromYMD (2009, DateUtil.FEBRUARY, 12),
				DateUtil.CreateFromYMD (2018, DateUtil.DECEMBER, 13),
				0.085,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  5.00  12/11/2019",
				DateUtil.CreateFromYMD (2014, DateUtil.NOVEMBER, 7),
				DateUtil.CreateFromYMD (2019, DateUtil.DECEMBER, 11),
				0.05,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  8.00  06/11/2020",
				DateUtil.CreateFromYMD (2010, DateUtil.FEBRUARY, 25),
				DateUtil.CreateFromYMD (2020, DateUtil.JUNE, 11),
				0.08,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  6.50  06/10/2021",
				DateUtil.CreateFromYMD (2011, DateUtil.FEBRUARY, 3),
				DateUtil.CreateFromYMD (2021, DateUtil.JUNE, 10),
				0.065,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  6.50  06/09/2022",
				DateUtil.CreateFromYMD (2012, DateUtil.FEBRUARY, 15),
				DateUtil.CreateFromYMD (2022, DateUtil.JUNE, 9),
				0.065,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  8.00  12/07/2023",
				DateUtil.CreateFromYMD (2003, DateUtil.OCTOBER, 30),
				DateUtil.CreateFromYMD (2023, DateUtil.DECEMBER, 7),
				0.065,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO 10.00  12/05/2024",
				DateUtil.CreateFromYMD (2005, DateUtil.JANUARY, 20),
				DateUtil.CreateFromYMD (2024, DateUtil.DECEMBER, 5),
				0.1,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  7.50  06/03/2027",
				DateUtil.CreateFromYMD (2007, DateUtil.JANUARY, 18),
				DateUtil.CreateFromYMD (2027, DateUtil.JUNE, 3),
				0.075,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  8.50  05/31/2029",
				DateUtil.CreateFromYMD (2009, DateUtil.JANUARY, 15),
				DateUtil.CreateFromYMD (2029, DateUtil.MAY, 31),
				0.085,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  7.75  05/29/2031",
				DateUtil.CreateFromYMD (2009, DateUtil.SEPTEMBER, 11),
				DateUtil.CreateFromYMD (2031, DateUtil.MAY, 29),
				0.0775,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  7.75  11/23/2034",
				DateUtil.CreateFromYMD (2014, DateUtil.APRIL, 11),
				DateUtil.CreateFromYMD (2034, DateUtil.NOVEMBER, 23),
				0.0775,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO 10.00  11/20/2036",
				DateUtil.CreateFromYMD (2006, DateUtil.OCTOBER, 26),
				DateUtil.CreateFromYMD (2036, DateUtil.NOVEMBER, 20),
				0.1,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  8.50  11/18/2038",
				DateUtil.CreateFromYMD (2009, DateUtil.JANUARY, 29),
				DateUtil.CreateFromYMD (2038, DateUtil.NOVEMBER, 18),
				0.085,
				currency,
				dayCount,
				2
			),
			FixedCouponBond (
				"MBONO  7.75  11/13/2042",
				DateUtil.CreateFromYMD (2012, DateUtil.APRIL, 20),
				DateUtil.CreateFromYMD (2042, DateUtil.NOVEMBER, 13),
				0.0775,
				currency,
				dayCount,
				2
			)
		};
	}

	private static final Map<JulianDate, CashFlowYieldDiscountFactor> BondYieldFlows (
		final Bond[] bondArray,
		final double[] yieldArray,
		final int valueDateJulian)
		throws Exception
	{
		JulianDate valueDate = new JulianDate (valueDateJulian);

		ValuationParams valuationParams = new ValuationParams (valueDate, valueDate, "");

		Map<JulianDate, CashFlowYieldDiscountFactor> dateYieldDiscountFactorMap =
			new TreeMap<JulianDate, CashFlowYieldDiscountFactor>();

		for (int bondIndex = 0; bondIndex < bondArray.length; ++bondIndex) {
			int bondCouponFrequency = bondArray[bondIndex].freq();

			String bondCouponCurrency = bondArray[bondIndex].currency();

			String bondCouponDayCount = bondArray[bondIndex].couponDC();

			for (CompositePeriod compositePeriod : bondArray[bondIndex].couponPeriods()) {
				int payDateJulian = compositePeriod.payDate();

				if (payDateJulian <= valueDateJulian) {
					continue;
				}

				double cashFlow = bondArray[bondIndex].couponMetrics (
					compositePeriod.endDate(),
					valuationParams,
					null
				).rate() / bondCouponFrequency;

				double yieldDiscountFactor = Helper.Yield2DF (
					bondCouponFrequency,
					yieldArray[bondIndex],
					Convention.YearFraction (
						valueDateJulian,
						payDateJulian,
						bondCouponDayCount,
						false,
						null,
						bondCouponCurrency
					)
				);

				JulianDate payDate = new JulianDate (payDateJulian);

				if (dateYieldDiscountFactorMap.containsKey (payDate)) {
					dateYieldDiscountFactorMap.get (payDate).accumulate (cashFlow, yieldDiscountFactor);
				} else {
					dateYieldDiscountFactorMap.put (
						payDate,
						new CashFlowYieldDiscountFactor (cashFlow, yieldDiscountFactor)
					);
				}
			}

			JulianDate maturityDate = bondArray[bondIndex].maturityDate();

			double yieldDiscountFactor = Helper.Yield2DF (
				bondCouponFrequency,
				yieldArray[bondIndex],
				Convention.YearFraction (
					valueDateJulian,
					maturityDate.julian(),
					bondCouponDayCount,
					false,
					null,
					bondCouponCurrency
				)
			);

			if (dateYieldDiscountFactorMap.containsKey (maturityDate)) {
				dateYieldDiscountFactorMap.get (maturityDate).accumulate (1., yieldDiscountFactor);
			} else {
				dateYieldDiscountFactorMap.put (
					maturityDate,
					new CashFlowYieldDiscountFactor (1., yieldDiscountFactor)
				);
			}
		}

		return dateYieldDiscountFactorMap;
	}

	private static final StretchBestFitResponse SBFR (
		final Map<JulianDate, CashFlowYieldDiscountFactor> dateYieldDiscountFactorMap)
		throws Exception
	{
		int mapSize = dateYieldDiscountFactorMap.size();

		int i = 0;
		int[] dateArray = new int[mapSize];
		double[] weightArray = new double[mapSize];
		double[] yieldDiscountFactorArray = new double[mapSize];

		for (Map.Entry<JulianDate, CashFlowYieldDiscountFactor> dateYieldDiscountFactorMapEntry :
			dateYieldDiscountFactorMap.entrySet())
		{
			CashFlowYieldDiscountFactor cashFlowYieldDiscountFactor =
				dateYieldDiscountFactorMapEntry.getValue();

			yieldDiscountFactorArray[i] = cashFlowYieldDiscountFactor.weightedDiscountFactor();

			weightArray[i] = cashFlowYieldDiscountFactor.cumulativeCashFlow();

			dateArray[i] = dateYieldDiscountFactorMapEntry.getKey().julian();

			++i;
		}

		return StretchBestFitResponse.Create (dateArray, yieldDiscountFactorArray, weightArray);
	}

	private static final MultiSegmentSequence BondRegressionSplineStretch (
		final JulianDate spotDate,
		final Bond[] bondArray,
		final int knotCount,
		final Map<JulianDate, CashFlowYieldDiscountFactor> dateYieldDiscountFactorMap)
		throws Exception
	{
		SegmentCustomBuilderControl segmentCustomBuilderControl = PolynomialSplineSegmentBuilder();

		double xFinish = bondArray[bondArray.length - 1].maturityDate().julian();

		double xStart = spotDate.julian();

		double xArray[] = new double[knotCount + 2];
		xArray[0] = xStart;

		for (int knotIndex = 1; knotIndex < xArray.length; ++knotIndex) {
			xArray[knotIndex] = xArray[knotIndex - 1] + (xFinish - xStart) / (knotCount + 1);
		}

		SegmentCustomBuilderControl[] segmentCustomBuilderControlArray =
			new SegmentCustomBuilderControl[xArray.length - 1]; 

		for (int knotIndex = 0; knotIndex < xArray.length - 1; ++knotIndex) {
			segmentCustomBuilderControlArray[knotIndex] = segmentCustomBuilderControl;
		}

		return MultiSegmentSequenceBuilder.CreateCalibratedStretchEstimator (
			"SPLINE_STRETCH",
			xArray,
			1.,
			null,
			segmentCustomBuilderControlArray,
			SBFR (dateYieldDiscountFactorMap), 
			BoundarySettings.NaturalStandard(),
			MultiSegmentSequence.CALIBRATE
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

		int knotCount = 10;
		String currency = "MXN";
		String dayCount = "30/360";

		JulianDate spotDate = DateUtil.CreateFromYMD (2015, DateUtil.JUNE, 13);

		double[] calibrationYieldArray =
		{
			0.0315960,
			0.0354184,
			0.0389543,
			0.0412860,
			0.0435245,
			0.0464521,
			0.0486307,
			0.0524561,
			0.0532168,
			0.0562230,
			0.0585227,
			0.0606205,
			0.0611038,
			0.0637935,
			0.0648727,
			0.0661705,
			0.0673744,
			0.0675774,
			0.0683684,
			0.0684978
		};

		Bond[] bondArray = CalibBondSet (currency, dayCount);

		Map<JulianDate, CashFlowYieldDiscountFactor> dateYieldDiscountFactorMap =
			BondYieldFlows (bondArray, calibrationYieldArray, spotDate.julian());

		MultiSegmentSequence multiSegmentSequence =
			BondRegressionSplineStretch (spotDate, bondArray, knotCount, dateYieldDiscountFactorMap);

		MergedDiscountForwardCurve discountCurve =
			new DiscountFactorDiscountCurve (currency, new OverlappingStretchSpan (multiSegmentSequence));

		System.out.println ("\n\n\t|--------------------------------------------|");

		System.out.println (
			"\t|  Curve Stretch [" +
			new JulianDate ((int) multiSegmentSequence.getLeftPredictorOrdinateEdge()) + " -> " +
			new JulianDate ((int) multiSegmentSequence.getRightPredictorOrdinateEdge()) + "]  |"
		);

		System.out.println ("\t|--------------------------------------------|");

		for (Map.Entry<JulianDate, CashFlowYieldDiscountFactor> dateYieldDiscountFactorMapEntry :
			dateYieldDiscountFactorMap.entrySet())
		{
			JulianDate dateKey = dateYieldDiscountFactorMapEntry.getKey();

			System.out.println (
				"\t|\t " + dateKey + " => " + FormatUtil.FormatDouble (
					dateYieldDiscountFactorMapEntry.getValue().weightedDiscountFactor(),
					1,
					4,
					1.
				) + " | " + FormatUtil.FormatDouble (
					discountCurve.df (dateKey.julian()),
					1,
					4,
					1.
				) + "     |"
			);
		}

		System.out.println ("\t|--------------------------------------------|\n\n");

		System.out.println ("\t|---------------------------------------------------------------||");

		System.out.println ("\t|     Market Yield vs. Regression Curve                         ||");

		System.out.println ("\t|---------------------------------------------------------------||");

		System.out.println ("\t|     L -> R                                                    ||");

		System.out.println ("\t|           Bond Name                                           ||");

		System.out.println ("\t|           Market Yield                                        ||");

		System.out.println ("\t|           Regressed Yield (Bond Basis)                        ||");

		System.out.println ("\t|           Regressed Yield (Yield Spread)                      ||");

		System.out.println ("\t|           Continuous Zero To Maturity                         ||");

		System.out.println ("\t|---------------------------------------------------------------||");

		ValuationParams valuationParams = new ValuationParams (spotDate, spotDate, "");

		CurveSurfaceQuoteContainer curveSurfaceQuoteContainer = MarketParamsBuilder.Discount (discountCurve);

		for (int bondIndex = 0; bondIndex < bondArray.length; ++bondIndex) {
			System.out.println (
				"\t| " + bondArray[bondIndex].name() + " ==> " + FormatUtil.FormatDouble (
					calibrationYieldArray[bondIndex],
					1,
					2,
					100.
				) + "% | " + FormatUtil.FormatDouble (
					bondArray[bondIndex].yieldFromBondBasis (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						0.
					),
					1,
					2,
					100.
				) + "% | " + FormatUtil.FormatDouble (
					bondArray[bondIndex].yieldFromYieldSpread (
						valuationParams,
						curveSurfaceQuoteContainer,
						null,
						0.
					),
					1,
					2,
					100.
				) + "% | " + FormatUtil.FormatDouble (
					discountCurve.zero (
						bondArray[bondIndex].maturityDate().julian()
					),
					1,
					2,
					100.
				) + "% || "
			);
		}

		System.out.println ("\t|---------------------------------------------------------------||\n\n");

		EnvManager.TerminateEnv();
	}
}
