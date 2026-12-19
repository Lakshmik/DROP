
package org.drip.dynamics.kolmogorov;

import org.drip.function.definition.R1ToR1;
import org.drip.measure.statistics.PopulationCentralMeasures;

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
 * <i>SteadyStateDistribution</i> holds the <i>PopulationCentralMeasures</i> and the Temporal Covariance
 * 	Distribution Instances. The References are:
 *  
 * 	<br><br>
 *  <ul>
 * 		<li>
 * 			Doob, J. L., (1942): The Brownian Movement and Stochastic Equations <i>Annals of Mathematics</i>
 * 				<b>43 (2)</b> 351-369
 * 		</li>
 * 		<li>
 * 			Gardiner, C. W. (1985): <i>Handbook of Stochastic Methods 2<sup>nd</sup> Edition</i>
 * 				<b>Springer-Verlag</b> Berlin Germany
 * 		</li>
 * 		<li>
 * 			Goerlich, R., M. Li, S. Albert, G. Manfredi, P. A. Hervieux, and C. Genet (2021): Noise and
 * 				Ergodic Properties of Brownian Motion in an Optical Tweezer: Looking at Regime Crossovers in
 * 				an Ornstein-Uhlenbeck <i>Process Physical Review E</i> <b>103 (3)</b> 032132
 * 		</li>
 * 		<li>
 * 			Risken, H. (1989): <i>The Fokker-Planck Equation: Methods of Solution and Applications</i>
 * 				<b>Springer-Verlag</b> New York NY
 * 		</li>
 * 		<li>
 * 			Wikipedia (2026): Ornstein–Uhlenbeck Process
 * 				https://en.wikipedia.org/wiki/Ornstein%E2%80%93Uhlenbeck_process
 * 		</li>
 *  </ul>
 *
 * 	It provides the following Functions:
 *
 *  <ul>
 * 		<li><i>SteadyStateDistribution</i> Constructor</li>
 * 		<li>Retrieve the Steady State <i>PopulationCentralMeasures</i> Instance</li>
 * 		<li>Retrieve the Steady State Time Auto-Covariance Function</li>
 * </ul>
 *
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/README.md">HJM, Hull White, LMM, and SABR Dynamic Evolution Models</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmik/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/README.md">Fokker Planck Kolmogorov Forward/Backward</a></td></tr>
 *  </table>
 *	<br>
 *
 * @author Lakshmi Krishnamurthy
 */

public class SteadyStateDistribution
{
	private R1ToR1 _timeAutocovariance = null;
	private PopulationCentralMeasures _centralMeasures = null;

	/**
	 * <i>SteadyStateDistribution</i> Constructor
	 * 
	 * @param centralMeasures Steady State <i>PopulationCentralMeasures</i> Instance
	 * @param timeAutocovariance Steady State Time Auto-Covariance Function
	 * 
	 * @throws Exception Thrown if the Inputs are Invalid
	 */

	public SteadyStateDistribution (
		final PopulationCentralMeasures centralMeasures,
		final R1ToR1 timeAutocovariance)
		throws Exception
	{
		if (null == (_centralMeasures = centralMeasures)) {
			throw new Exception ("SteadyStateDistribution Constructor => Invalid Inputs");
		}

		_timeAutocovariance = timeAutocovariance;
	}

	/**
	 * Retrieve the Steady State <i>PopulationCentralMeasures</i> Instance
	 * 
	 * @return Steady State <i>PopulationCentralMeasures</i> Instance
	 */

	public PopulationCentralMeasures centralMeasures()
	{
		return _centralMeasures;
	}

	/**
	 * Retrieve the Steady State Time Auto-Covariance Function
	 * 
	 * @return Steady State Time Auto-Covariance Function
	 */

	public R1ToR1 _timeAutocovariance()
	{
		return _timeAutocovariance;
	}
}
