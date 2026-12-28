
package org.drip.state.municipal;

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
 * <i>SegmentCentralYieldSuite</i> holds the Suite of "Central" Yields of a Segment calibrated for Market
 *  Yields according to the Kalotay, Williams, and Fabozzi (1993) Tree-based Model for valuing bonds with
 *  Embedded Options. The References are:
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
 *	<br>
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/state/README.md">Latent State Inference and Creation Utilities</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/state/municipal/README.md">Municipal Latent State Curve Estimator</a></td></tr>
 *  </table>
 *	<br>
 *
 * @author Lakshmi Krishnamurthy
 */

public class SegmentCentralYieldSuite
{
	private double _base = Double.NaN;
	private double _mean = Double.NaN;
	private double _median = Double.NaN;
	private double _effective = Double.NaN;

	/**
	 * Generate the <i>SegmentCentralYieldSuite</i> Instance from a Single Segment Yield Realization
	 * 
	 * @param segmentYieldRealization Segment Yield Realization
	 * 
	 * @return <i>SegmentCentralYieldSuite</i> Instance from a Single Segment Yield Realization
	 */

	public static final SegmentCentralYieldSuite SingleRealization (
		final double segmentYieldRealization)
	{
		try {
			return new SegmentCentralYieldSuite (
				segmentYieldRealization,
				segmentYieldRealization,
				segmentYieldRealization,
				segmentYieldRealization
			);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * <i>SegmentCentralYieldSuite</i> Constructor
	 * 
	 * @param base Segment Base Yield
	 * @param effective Segment's Effective Yield
	 * @param mean Segment Mean Yield
	 * @param median Segment Median Yield
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public SegmentCentralYieldSuite (
		final double base,
		final double effective,
		final double mean,
		final double median)
		throws Exception
	{
		if (!NumberUtil.IsValid (_base = base) ||
			!NumberUtil.IsValid (_effective = effective) ||
			!NumberUtil.IsValid (_mean = mean) ||
			!NumberUtil.IsValid (_median = median))
		{
			throw new Exception ("SegmentCentralYieldSuite Constructor => Invalid Inputs");
		}
	}

	/**
	 * Retrieve the Segment Base Yield
	 * 
	 * @return The Segment Base Yield
	 */

	public double base()
	{
		return _base;
	}

	/**
	 * Retrieve the Segment's Effective Yield
	 * 
	 * @return The Segment's Effective Yield
	 */

	public double effective()
	{
		return _effective;
	}

	/**
	 * Retrieve the Segment Mean Yield
	 * 
	 * @return The Segment Mean Yield
	 */

	public double mean()
	{
		return _mean;
	}

	/**
	 * Retrieve the Segment Median Yield
	 * 
	 * @return The Segment Median Yield
	 */

	public double median()
	{
		return _median;
	}

	/**
	 * Generate a String Version of the State
	 * 
	 * @param prefix Prefix
	 * 
	 * @return String Version of the State
	 */

	public String toString (
		final String prefix)
	{
		return prefix + "Segment Base Yield => " + FormatUtil.FormatDouble (_base, 1, 3, 100.) +
			"%; Segment Effective Yield => " + FormatUtil.FormatDouble (_effective, 1, 3, 100.) +
			"%; Segment Mean Yield => " + FormatUtil.FormatDouble (_mean, 1, 3, 100.) +
			"%; Segment Median Yield => " + FormatUtil.FormatDouble (_median, 1, 3, 100.) + "%";
	}

	/**
	 * Generate a String Version of the State
	 * 
	 * @return String Version of the State
	 */

	@Override public String toString()
	{
		return toString ("");
	}
}
