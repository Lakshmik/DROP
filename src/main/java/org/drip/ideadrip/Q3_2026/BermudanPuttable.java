
package org.drip.ideadrip.Q3_2026;

import java.util.List;
import java.util.TreeMap;

import org.drip.analytics.cashflow.CompositePeriod;
import org.drip.analytics.date.DateUtil;
import org.drip.analytics.date.JulianDate;
import org.drip.numerical.common.NumberUtil;
import org.drip.product.creator.BondBuilder;
import org.drip.product.credit.BondComponent;
import org.drip.product.params.EmbeddedOptionSchedule;
import org.drip.service.common.FormatUtil;
import org.drip.service.env.EnvManager;
import org.drip.state.eostree.FullBondEvaluator;
import org.drip.state.eostree.FullBondValueGrid;
import org.drip.state.eostree.SliceElastic;
import org.drip.state.eostree.VertexElastic;
import org.drip.state.eostree.VertexInelastic;
import org.drip.state.municipal.CalibrationSegmentElastic;
import org.drip.state.municipal.ExplicitBootMuniCurve;
import org.drip.state.municipal.KalotayWilliamsFabozzi;
import org.drip.state.municipal.SegmentElastic;

/*
 * -*- mode: java; tab-width: 4; indent-tabs-mode: nil; c-basic-offset: 4 -*-
 */

/*!
 * Copyright (C) 2030 Lakshmi Krishnamurthy
 * Copyright (C) 2029 Lakshmi Krishnamurthy
 * Copyright (C) 2028 Lakshmi Krishnamurthy
 * Copyright (C) 2027 Lakshmi Krishnamurthy
 * Copyright (C) 2026 Lakshmi Krishnamurthy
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
 * <i>BermudanPuttable</i> illustrates Vertex Event Construction and Value Tree Generation for a Bond with a
 * 	Bermudan Embedded Put Schedule using the Grid Layout in Kalotay, Williams, and Fabozzi (1993). The
 * 	References are:
 *  
 * 	<br>
 *  <ul>
 * 		<li>
 * 			Black, F., E. Derman, and W. Toy (1990): A One-Factor Model of Interest Rates and Its Application
 * 				to Treasury Bond Options <i>Financial Analysis Journal</i> <b>46 (1)</b> 33-39
 * 		</li>
 * 		<li>
 * 			Hull, J. and A. White (1990a): Valuing Derivative Securities Using the Explicit Finite Difference
 * 				Method <i>Journal of Financial and Quantitative Analysis</i> <b>25 (1)</b> 87-100
 * 		</li>
 * 		<li>
 * 			Hull, J. and A. White (1990b): Pricing Interest-Rate-Derivative Securities <i>Review of Financial
 * 				Studies</i> <b>3 (4)</b> 573-592
 * 		</li>
 * 		<li>
 * 			Kalotay, A. J. and G. O. Williams (1992): The Valuation and Management of Bonds with Sinking Fund
 * 				Provisions <i>Financial Analysis Journal</i> <b>48 (2)</b> 59-67
 * 		</li>
 * 		<li>
 * 			Kalotay, A. J., G. O. Williams, and F. J. Fabozzi (1993): A Model for Valuing Bonds and Embedded
 * 				Options <i>Financial Analysis Journal</i> <b>49 (3)</b> 35-46
 * 		</li>
 *  </ul>
 * 
 * <br><br>
 *  <ul>
 *		<li><b>Module </b> = <a href = "https://github.com/lakshmiDRIP/DROP/tree/master/ComputationalCore.md">Computational Core Module</a></li>
 *		<li><b>Library</b> = <a href = "https://github.com/lakshmiDRIP/DROP/tree/master/NumericalAnalysisLibrary.md">Numerical Analysis Library</a></li>
 *		<li><b>Project</b> = <a href = "https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/README.md">DROP API Construction and Usage</a></li>
 *		<li><b>Package</b> = <a href = "https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/eosgrid/README.md">EOS Bonds Tree Grids Analyzer</a></li>
 *  </ul>
 * <br><br>
 *
 * @author Lakshmi Krishnamurthy
 */

public class BermudanPuttable
{

	private static final TreeMap<Double, Double> TimeToCalibrationYieldMapInput()
	{
		TreeMap<Double, Double> timeToCalibrationYieldMap = new TreeMap<Double, Double>();

		timeToCalibrationYieldMap.put (1., 0.02523);

		timeToCalibrationYieldMap.put (2., 0.02595);

		timeToCalibrationYieldMap.put (3., 0.02673);

		timeToCalibrationYieldMap.put (4., 0.02758);

		timeToCalibrationYieldMap.put (5., 0.02848);

		timeToCalibrationYieldMap.put (6., 0.02944);

		timeToCalibrationYieldMap.put (7., 0.03044);

		timeToCalibrationYieldMap.put (8., 0.03148);

		timeToCalibrationYieldMap.put (9., 0.03255);

		timeToCalibrationYieldMap.put (10., 0.03365);

		timeToCalibrationYieldMap.put (11., 0.03477);

		timeToCalibrationYieldMap.put (12., 0.03589);

		timeToCalibrationYieldMap.put (13., 0.03699);

		timeToCalibrationYieldMap.put (14., 0.03806);

		timeToCalibrationYieldMap.put (15., 0.03905);

		timeToCalibrationYieldMap.put (16., 0.03998);

		timeToCalibrationYieldMap.put (17., 0.04082);

		timeToCalibrationYieldMap.put (18., 0.04158);

		timeToCalibrationYieldMap.put (19., 0.04228);

		timeToCalibrationYieldMap.put (20., 0.04290);

		timeToCalibrationYieldMap.put (21., 0.04346);

		timeToCalibrationYieldMap.put (22., 0.04396);

		timeToCalibrationYieldMap.put (23., 0.04440);

		timeToCalibrationYieldMap.put (24., 0.04478);

		timeToCalibrationYieldMap.put (25., 0.04511);

		timeToCalibrationYieldMap.put (26., 0.04539);

		timeToCalibrationYieldMap.put (27., 0.04562);

		timeToCalibrationYieldMap.put (28., 0.04581);

		timeToCalibrationYieldMap.put (29., 0.04596);

		timeToCalibrationYieldMap.put (30., 0.04608);

		return timeToCalibrationYieldMap;
	}

	private static final BondComponent CandidateBond (
		final String currency)
		throws Exception
	{
		double coupon = 0.0270;
		int couponFrequency = 2;
		String cusip = "Yulin";
		String dayCount = "30/360";

		JulianDate maturityDate = DateUtil.CreateFromYMD (2031, 8, 8);

		JulianDate effectiveDate = DateUtil.CreateFromYMD (2016, 8, 8);

		return BondBuilder.CreateSimpleFixed (
			cusip,
			currency,
			cusip,
			coupon,
			couponFrequency,
			dayCount,
			effectiveDate,
			maturityDate,
			null,
			null
		);
	}

	private static final void SetEmbeddedCallSchedule (
		final BondComponent bond)
		throws Exception
	{
		int[] exerciseDateArray =
		{
			DateUtil.CreateFromYMD (2017,  2,  8).julian(),
			DateUtil.CreateFromYMD (2017,  5,  8).julian(),
			DateUtil.CreateFromYMD (2017,  8,  8).julian(),
			DateUtil.CreateFromYMD (2017, 11,  8).julian(),
			DateUtil.CreateFromYMD (2018,  2,  8).julian(),
			DateUtil.CreateFromYMD (2018,  5,  8).julian(),
			DateUtil.CreateFromYMD (2018,  8,  8).julian(),
			DateUtil.CreateFromYMD (2018, 11,  8).julian(),
			DateUtil.CreateFromYMD (2019,  2,  8).julian(),
			DateUtil.CreateFromYMD (2019,  5,  8).julian(),
			DateUtil.CreateFromYMD (2019,  8,  8).julian(),
			DateUtil.CreateFromYMD (2019, 11,  8).julian(),
			DateUtil.CreateFromYMD (2020,  2,  8).julian(),
			DateUtil.CreateFromYMD (2020,  5,  8).julian(),
			DateUtil.CreateFromYMD (2020,  8,  8).julian(),
			DateUtil.CreateFromYMD (2020, 11,  8).julian(),
			DateUtil.CreateFromYMD (2021,  2,  8).julian(),
			DateUtil.CreateFromYMD (2021,  5,  8).julian(),
			DateUtil.CreateFromYMD (2021,  8,  8).julian(),
			DateUtil.CreateFromYMD (2021, 11,  8).julian(),
			DateUtil.CreateFromYMD (2022,  2,  8).julian(),
			DateUtil.CreateFromYMD (2022,  5,  8).julian(),
			DateUtil.CreateFromYMD (2022,  8,  8).julian(),
			DateUtil.CreateFromYMD (2022, 11,  8).julian(),
			DateUtil.CreateFromYMD (2023,  2,  8).julian(),
			DateUtil.CreateFromYMD (2023,  5,  8).julian(),
			DateUtil.CreateFromYMD (2023,  8,  8).julian(),
			DateUtil.CreateFromYMD (2023, 11,  8).julian(),
			DateUtil.CreateFromYMD (2024,  2,  8).julian(),
			DateUtil.CreateFromYMD (2024,  5,  8).julian(),
			DateUtil.CreateFromYMD (2024,  8,  8).julian(),
			DateUtil.CreateFromYMD (2024, 11,  8).julian(),
			DateUtil.CreateFromYMD (2025,  2,  8).julian(),
			DateUtil.CreateFromYMD (2025,  5,  8).julian(),
			DateUtil.CreateFromYMD (2025,  8,  8).julian(),
			DateUtil.CreateFromYMD (2025, 11,  8).julian(),
			DateUtil.CreateFromYMD (2026,  2,  8).julian(),
			DateUtil.CreateFromYMD (2026,  5,  8).julian(),
			DateUtil.CreateFromYMD (2026,  8,  8).julian(),
			DateUtil.CreateFromYMD (2026, 11,  8).julian(),
			DateUtil.CreateFromYMD (2027,  2,  8).julian(),
			DateUtil.CreateFromYMD (2027,  5,  8).julian(),
			DateUtil.CreateFromYMD (2027,  8,  8).julian(),
			DateUtil.CreateFromYMD (2027, 11,  8).julian(),
			DateUtil.CreateFromYMD (2028,  2,  8).julian(),
			DateUtil.CreateFromYMD (2028,  5,  8).julian(),
			DateUtil.CreateFromYMD (2028,  8,  8).julian(),
			DateUtil.CreateFromYMD (2028, 11,  8).julian(),
			DateUtil.CreateFromYMD (2029,  2,  8).julian(),
			DateUtil.CreateFromYMD (2029,  5,  8).julian(),
			DateUtil.CreateFromYMD (2029,  8,  8).julian(),
			DateUtil.CreateFromYMD (2029, 11,  8).julian(),
			DateUtil.CreateFromYMD (2030,  2,  8).julian(),
			DateUtil.CreateFromYMD (2030,  5,  8).julian(),
			DateUtil.CreateFromYMD (2030,  8,  8).julian(),
			DateUtil.CreateFromYMD (2030, 11,  8).julian(),
			DateUtil.CreateFromYMD (2031,  2,  8).julian(),
			DateUtil.CreateFromYMD (2031,  5,  8).julian(),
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
			1.
		};

		bond.setEmbeddedPutSchedule (
			new EmbeddedOptionSchedule (
				exerciseDateArray,
				exercisePriceArray,
				true,
				30,
				false,
				Double.NaN,
				"",
				Double.NaN
			)
		);
	}

	private static final void CalibrationSegmentElasticsDump (
		final TreeMap<Double, CalibrationSegmentElastic> pillarTimeToCalibrationSegmentElasticMap)
	{
		System.out.println ("\t||-------------------------------------------------|");

		System.out.println ("\t||         CALIBRATION SEGMENT ELASTIC MAP         |");

		System.out.println ("\t||-------------------------------------------------|");

		System.out.println ("\t||  L -> R:                                        |");

		System.out.println ("\t||    - Pillar Time (Years)                        |");

		System.out.println ("\t||    - Market Yield to the Pillar Vertex          |");

		System.out.println ("\t||    - Forward Yield of the Segment               |");

		System.out.println ("\t||    - Segment Starting Discount Factor           |");

		System.out.println ("\t||    - Segment Ending Discount Factor             |");

		System.out.println ("\t||-------------------------------------------------|");

		for (Double pillarTime : pillarTimeToCalibrationSegmentElasticMap.keySet()) {
			CalibrationSegmentElastic calibrationSegmentElastic =
				pillarTimeToCalibrationSegmentElasticMap.get (pillarTime);

			System.out.println (
				"\t|| " + FormatUtil.FormatDouble (pillarTime, 2, 4, 1.) + " =>" +
					FormatUtil.FormatDouble (calibrationSegmentElastic.marketYield(), 1, 3, 100.) + "% |" +
					FormatUtil.FormatDouble (calibrationSegmentElastic.forwardYield(), 1, 3, 100.) + "% |" +
					FormatUtil.FormatDouble (calibrationSegmentElastic.beginDiscountFactor(), 1, 5, 1.) +
						" |" +
					FormatUtil.FormatDouble (calibrationSegmentElastic.endDiscountFactor(), 1, 5, 1.) + " |"
			);
		}

		System.out.println ("\t||-------------------------------------------------|");

		System.out.println();
	}

	private static final void KalotayWilliamsFabozziCalibrationSegmentsDump (
		final TreeMap<Double, List<SegmentElastic>> pillarTimeToSegmentElasticListMap)
	{
		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||                       KALOTAY-WILLIAMS-FABOZZI FORWARD YIELD TREE                        |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||  L -> R:                                                                                 |"
		);

		System.out.println (
			"\t||    - Pillar Time (Years)                                                                 |"
		);

		System.out.println (
			"\t||    - List of Segment Forward Yields                                                      |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		for (double pillarTime : pillarTimeToSegmentElasticListMap.keySet()) {
			String segmentElasticListDisplay =
				"\t|| " + FormatUtil.FormatDouble (pillarTime, 2, 4, 1., false) + " => ";

			for (SegmentElastic segmentElastic : pillarTimeToSegmentElasticListMap.get (pillarTime)) {
				segmentElasticListDisplay +=
					FormatUtil.FormatDouble (segmentElastic.forwardYield(), 1, 3, 100., false) + "% | ";
			}

			System.out.println (segmentElasticListDisplay);
		}

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println();
	}

	private static final void BondStaticDump (
		final BondComponent bond)
	{
		System.out.println ("\t||-------------------------------------------------|");

		System.out.println ("\t||             BOND REFERENCE SETTINGS             |");

		System.out.println ("\t||-------------------------------------------------|");

		System.out.println ("\t|| Effective Date    => " + bond.effectiveDate());

		System.out.println ("\t|| First Coupon Date => " + bond.firstCouponDate());

		System.out.println ("\t|| Maturity Date     => " + bond.maturityDate());

		System.out.println (
			"\t|| Coupon Rate (%)   => " +
				FormatUtil.FormatDouble (bond.couponSetting().couponRate(), 1, 4, 100., false) + "%"
		);

		System.out.println ("\t|| Coupon Frequency  => " + bond.freq());

		System.out.println ("\t|| Coupon Daycount   => " + bond.couponDC());

		System.out.println ("\t|| Accrual Daycount  => " + bond.accrualDC());

		System.out.println ("\t||-------------------------------------------------|");

		System.out.println();
	}

	private static final void BondCashflowDump (
		final BondComponent bond,
		final int spotDateJulian)
		throws Exception
	{
		System.out.println (
			"\t||-----------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||                              BOND CASH-FLOW SCHEDULE                              |"
		);

		System.out.println (
			"\t||-----------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||  L -> R:                                                                          |"
		);

		System.out.println (
			"\t||    - Period Start Date                                                            |"
		);

		System.out.println (
			"\t||    - Period End Date                                                              |"
		);

		System.out.println (
			"\t||    - Period Pay Date                                                              |"
		);

		System.out.println (
			"\t||    - Coupon DCF                                                                   |"
		);

		System.out.println (
			"\t||    - Coupon Rate                                                                  |"
		);

		System.out.println (
			"\t||    - Coupon Notional                                                              |"
		);

		System.out.println (
			"\t||    - Coupon Amount                                                                |"
		);

		System.out.println (
			"\t||-----------------------------------------------------------------------------------|"
		);

		double couponRate = bond.couponSetting().couponRate();

		for (CompositePeriod period : bond.couponPeriods()) {
			int periodPayDateJulian = period.payDate();

			if (periodPayDateJulian < spotDateJulian) {
				continue;
			}

			double couponDCF = period.couponDCF();

			double couponNotional = bond.notional (periodPayDateJulian);

			System.out.println (
				"\t|| [" + new JulianDate (period.startDate()) +
					" -> " + new JulianDate (period.endDate()) + "] => " +
					new JulianDate (periodPayDateJulian) + " | " +
					FormatUtil.FormatDouble (couponDCF, 1, 4, 1., false) + " | " +
					FormatUtil.FormatDouble (couponRate, 1, 4, 1., false) + " | " +
					FormatUtil.FormatDouble (couponNotional, 1, 4, 1., false) + " | " +
					FormatUtil.FormatDouble (couponNotional * couponDCF * couponRate, 1, 6, 1., false) + " |"
			);
		}

		System.out.println (
			"\t||-----------------------------------------------------------------------------------|"
		);

		System.out.println();
	}

	private static final void DumpExerciseSchedule (
		final BondComponent bond,
		final int spotDateJulian)
	{
		EmbeddedOptionSchedule embeddedOptionSchedule = bond.callSchedule();

		if (null == embeddedOptionSchedule) {
			embeddedOptionSchedule = bond.putSchedule();
		}

		int[] exerciseDateArray = null == embeddedOptionSchedule ?
			null : embeddedOptionSchedule.exerciseDates (spotDateJulian);

		double[] exerciseFactorArray = null == embeddedOptionSchedule ?
			null : embeddedOptionSchedule.exerciseFactors (spotDateJulian);

		if (null != exerciseDateArray && null != exerciseFactorArray) {
			System.out.println ("\t||--------------------------------|");

			System.out.println (
				"\t|| Exercise Type       => " + (embeddedOptionSchedule.isPut() ? "PUT" : "CALL") + "    |"
			);

			System.out.println (
				"\t|| Notification Period => " + embeddedOptionSchedule.exerciseNoticePeriod() + "      |"
			);

			System.out.println ("\t||--------------------------------|");

			System.out.println ("\t||       EXERCISE SCHEDULE        |");

			System.out.println ("\t||--------------------------------|");

			for (int exerciseIndex = 0; exerciseIndex < exerciseDateArray.length; ++exerciseIndex) {
				System.out.println (
					"\t|| " + FormatUtil.FormatDouble (
						(exerciseDateArray[exerciseIndex] - spotDateJulian) / 365.25,
						1,
						4,
						1.
					) + " | " + new JulianDate (exerciseDateArray[exerciseIndex]) + " |" +
					FormatUtil.FormatDouble (
						exerciseFactorArray[exerciseIndex],
						1,
						4,
						1.
					) + " |"
				);
			}

			System.out.println ("\t||--------------------------------|");
		}

		System.out.println();
	}

	private static final void PrintSliceElastic (
		final SliceElastic sliceElastic)
	{
		double[] flatYieldArray = sliceElastic.flatYieldArray();

		double[] discountFactorArray = sliceElastic.discountFactorArray();

		VertexInelastic leftVertexInelastic = sliceElastic.leftVertexInelastic();

		VertexInelastic rightVertexInelastic = sliceElastic.rightVertexElastic().inelastic();

		String dump = "\t|| [" + leftVertexInelastic.date() + " - " + rightVertexInelastic.date() + "] | [" +
			FormatUtil.FormatDouble (leftVertexInelastic.time(), 2, 3, 1., false) + " - " +
			FormatUtil.FormatDouble (rightVertexInelastic.time(), 2, 3, 1., false) + "] | ";

		for (int yieldIndex = 0; yieldIndex < flatYieldArray.length; ++yieldIndex) {
			dump += "{" + FormatUtil.FormatDouble (flatYieldArray[yieldIndex], 2, 2, 100., false) + "%; " +
				FormatUtil.FormatDouble (discountFactorArray[yieldIndex], 1, 3, 1., false) + "} | ";
		}

		System.out.println (dump);
	}

	private static final void PrintSliceElastic (
		final List<SliceElastic> sliceElasticList)
	{
		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||              SLICE VERTEX TIME AND REALIZED FORWARD YIELD/DISCOUNT FACTORS               |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||    - Slice Date Range                                                                    |"
		);

		System.out.println (
			"\t||    - Slice Time Range                                                                    |"
		);

		System.out.println (
			"\t||    - Array of {Slice Forward Yield; Slice Discount Factor} Pairs                         |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		for (SliceElastic sliceElastic : sliceElasticList) {
			PrintSliceElastic (sliceElastic);
		}

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println();
	}

	private static final void PrintVertexInelastic (
		final VertexInelastic vertexInelastic,
		final TreeMap<Double, Double> exerciseTimeToPriceMap,
		final boolean isPut)
	{
		double time = vertexInelastic.time();

		String exercisePrice = "       ";
		String exerciseType = "    ";

		if (null != exerciseTimeToPriceMap && exerciseTimeToPriceMap.containsKey (time)) {
			exercisePrice = FormatUtil.FormatDouble (exerciseTimeToPriceMap.get (time), 1, 4, 1.);

			exerciseType = (isPut ? "PUT " : "CALL");
		}

		System.out.println (
			"\t|| " + FormatUtil.FormatDouble (time, 1, 5, 1.) +
			" | " + vertexInelastic.date() +
			" | " + vertexInelastic.eventFlags() +
			" |" + exercisePrice +
			" | " + exerciseType +
			" |" + FormatUtil.FormatDouble (vertexInelastic.payAmount(), 1, 5, 1.) +
			" |" + FormatUtil.FormatDouble (vertexInelastic.accrual().amount(), 1, 5, 1.) + " |"
		);
	}

	private static final void PrintVertexInelastic (
		final List<SliceElastic> sliceElasticList)
	{
		SliceElastic firstSliceElastic = sliceElasticList.get (0);

		boolean isPut = firstSliceElastic.isPut();

		TreeMap<Double, Double> exerciseTimeToPriceMap = firstSliceElastic.exerciseTimeToPriceMap();

		System.out.println ("\t||-----------------------------------------------------------------------|");

		System.out.println ("\t||                    SLICE VERTEX INELASTIC MEASURES                    |");

		System.out.println ("\t||-----------------------------------------------------------------------|");

		System.out.println ("\t||  L -> R:                                                              |");

		System.out.println ("\t||    - Pillar Time                                                      |");

		System.out.println ("\t||    - Pillar Date                                                      |");

		System.out.println ("\t||    - Event Flags                                                      |");

		System.out.println ("\t||    - Exercise Price                                                   |");

		System.out.println ("\t||    - Exercise Type                                                    |");

		System.out.println ("\t||    - Payment Amount                                                   |");

		System.out.println ("\t||    - Accrual Amount                                                   |");

		System.out.println ("\t||-----------------------------------------------------------------------|");

		for (SliceElastic sliceElastic : sliceElasticList) {
			PrintVertexInelastic (
				sliceElastic.rightVertexElastic().inelastic(),
				exerciseTimeToPriceMap,
				isPut
			);
		}

		PrintVertexInelastic (
			sliceElasticList.get (sliceElasticList.size() - 1).leftVertexElastic().inelastic(),
			exerciseTimeToPriceMap,
			isPut
		);

		System.out.println ("\t||-----------------------------------------------------------------------|");

		System.out.println();
	}

	private static final void DumpEventsLegend()
	{
		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||                                  EVENT INDICATOR LEGEND                                  |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||   - A: ACCRUAL EVENT                                                                     |"
		);

		System.out.println (
			"\t||   - C: CALIBRATION PILLAR EVENT                                                          |"
		);

		System.out.println (
			"\t||   - E: EXERCISE EVENT                                                                    |"
		);

		System.out.println (
			"\t||   - F: FULL COUPON EVENT                                                                 |"
		);

		System.out.println (
			"\t||   - M: MATURITY EVENT                                                                    |"
		);

		System.out.println (
			"\t||   - P: PRINCIPAL PAYDOWN EVENT                                                           |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println();
	}

	private static final void PrintVertexElastic (
		final VertexElastic vertexElastic,
		final SliceElastic containingSlice)
	{
		VertexInelastic vertexInelastic = vertexElastic.inelastic();

		System.out.println (
			"\t|| " + FormatUtil.FormatDouble (vertexInelastic.time(), 1, 5, 1.) +
			" | " + vertexInelastic.date() +
			" |" + NumberUtil.ArrayRow (vertexElastic.postExerciseDirtyPVArray(), 1, 5, false) + " |"
		);
	}

	private static final void PrintVertexElastic (
		final List<SliceElastic> sliceElasticList)
	{
		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||                     SLICE VERTEX TIME AND POST-EXERCISE DIRTY PRICES                     |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println (
			"\t||  L -> R:                                                                                 |"
		);

		System.out.println (
			"\t||    - Pillar Time                                                                         |"
		);

		System.out.println (
			"\t||    - Pillar Date                                                                         |"
		);

		System.out.println (
			"\t||    - List of Vertex Post-exercise Dirty Prices                                           |"
		);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		for (SliceElastic sliceElastic : sliceElasticList) {
			PrintVertexElastic (sliceElastic.rightVertexElastic(), sliceElastic);
		}

		SliceElastic leftSliceElastic = sliceElasticList.get (sliceElasticList.size() - 1);

		PrintVertexElastic (leftSliceElastic.leftVertexElastic(), leftSliceElastic);

		System.out.println (
			"\t||------------------------------------------------------------------------------------------|"
		);

		System.out.println();
	}

	private static final void PrintVertexElasticTrajectory (
		final VertexElastic vertexElastic)
	{
		VertexInelastic vertexInelastic = vertexElastic.inelastic();

		double time = vertexInelastic.time();

		System.out.println (
			"\t||-------------------------------------------------------------------------------------------"
		);

		System.out.println (
			"\t|| Time: " + FormatUtil.FormatDouble (time, 1, 5, 1.) + "; Date: " + vertexInelastic.date()
		);

		System.out.println (
			"\t||-------------------------------------------------------------------------------------------"
		);

		System.out.println (
			"\t||\tPre Exercise Clean PV  => [" +
				NumberUtil.ArrayRow (vertexElastic.preExerciseCleanPVArray(), 1, 5, false) + "]"
		);

		System.out.println (
			"\t||\tPost Exercise Clean PV => [" +
				NumberUtil.ArrayRow (vertexElastic.postExerciseCleanPVArray(), 1, 5, false) + "]"
		);

		System.out.println (
			"\t||\tPre Exercise Dirty PV  => [" +
				NumberUtil.ArrayRow (vertexElastic.preExerciseDirtyPVArray(), 1, 5, false) + "]"
		);

		System.out.println (
			"\t||\tPost Exercise Dirty PV => [" +
				NumberUtil.ArrayRow (vertexElastic.postExerciseDirtyPVArray(), 1, 5, false) + "]"
		);

		System.out.println (
			"\t||-------------------------------------------------------------------------------------------"
		);
	}

	private static final void PrintSliceElasticTrajectory (
		final List<SliceElastic> sliceElasticList)
	{
		for (SliceElastic sliceElastic : sliceElasticList) {
			PrintVertexElasticTrajectory (sliceElastic.rightVertexElastic());
		}

		PrintVertexElasticTrajectory (
			sliceElasticList.get (sliceElasticList.size() - 1).leftVertexElastic()
		);

		System.out.println();
	}

	private static final void DumpExerciseProbabilityMap (
		final TreeMap<Double, Double> exerciseProbabilityMap)
	{
		System.out.println ("\t||-------------------|");

		System.out.println ("\t||   EXERCISE PROB   |");

		System.out.println ("\t||-------------------|");

		for (double exerciseTime : exerciseProbabilityMap.keySet()) {
			System.out.println (
				"\t|| " + FormatUtil.FormatDouble (exerciseTime, 2, 4, 1., false) + " => " +
					FormatUtil.FormatDouble (exerciseProbabilityMap.get (exerciseTime), 2, 1, 100., false) +
					"% |"
			);
		}

		System.out.println ("\t||-------------------|");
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
		EnvManager.InitEnv ("");

		String currency = "USD";
		String code = "TRADEWEB AAA";
		double annualizedForwardYieldVolatility = 0.1;

		JulianDate spotDate = DateUtil.CreateFromYMD (2017, DateUtil.MARCH, 10);

		TreeMap<Double, Double> timeToCalibrationYieldMapInput = TimeToCalibrationYieldMapInput();

		BondComponent bond = CandidateBond (currency);

		SetEmbeddedCallSchedule (bond);

		int spotDateJulian = spotDate.julian();

		ExplicitBootMuniCurve explicitBootMuniCurve = new ExplicitBootMuniCurve (
			spotDateJulian,
			code,
			currency
		);

		for (double endTime : timeToCalibrationYieldMapInput.keySet()) {
			explicitBootMuniCurve.setNodeValue ((int) endTime, timeToCalibrationYieldMapInput.get (endTime));
		}

		KalotayWilliamsFabozzi kalotayWilliamsFabozzi = explicitBootMuniCurve.kalotayWilliamsFabozzi();

		kalotayWilliamsFabozzi.applySegmentBaseYield (
			annualizedForwardYieldVolatility,
			KalotayWilliamsFabozzi.EVOLUTION_MEAN_ADJUSTED_SEGMENT_YIELD
		);

		System.out.println ("\t||--------------------------|");

		System.out.println ("\t|| Spot Date => " + spotDate + " |");

		System.out.println ("\t||--------------------------|");

		System.out.println();

		CalibrationSegmentElasticsDump (kalotayWilliamsFabozzi.pillarTimeToCalibrationSegmentElasticMap());

		KalotayWilliamsFabozziCalibrationSegmentsDump (
			kalotayWilliamsFabozzi.pillarTimeToSegmentElasticListMap()
		);

		BondStaticDump (bond);

		BondCashflowDump (bond, spotDateJulian);

		DumpExerciseSchedule (bond, spotDateJulian);

		FullBondValueGrid valueGrid =
			(FullBondValueGrid) new FullBondEvaluator (bond).valueGrid (spotDate, kalotayWilliamsFabozzi);

		List<SliceElastic> sliceElasticList = valueGrid.sliceElasticList();

		PrintSliceElastic (sliceElasticList);

		PrintVertexInelastic (sliceElasticList);

		DumpEventsLegend();

		PrintVertexElastic (sliceElasticList);

		PrintSliceElasticTrajectory (sliceElasticList);

		DumpExerciseProbabilityMap (valueGrid.exerciseProbabilityMap());

		EnvManager.TerminateEnv();
	}
}
