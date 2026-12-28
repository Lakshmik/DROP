
package org.drip.state.basis;

import org.drip.analytics.date.JulianDate;
import org.drip.analytics.definition.Curve;
import org.drip.analytics.input.CurveConstructionInputSet;
import org.drip.analytics.support.CaseInsensitiveTreeMap;
import org.drip.numerical.differentiation.WengertJacobian;
import org.drip.param.definition.ManifestMeasureTweak;
import org.drip.product.definition.CalibratableComponent;
import org.drip.state.identifier.CustomLabel;
import org.drip.state.identifier.ForwardLabel;
import org.drip.state.identifier.LatentStateLabel;
import org.drip.state.representation.LatentState;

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
 * <i>BasisCurve</i> is the Stub for the Basis between a Pair of Forward Curves. It exposes the following
 *  functions:
 *
 *  <ul>
 * 		<li>Basis Latent State</li>
 * 		<li>Basis Latent State Quantification Metric - Discount Factor</li>
 * 		<li>Get the Curve Latent State Identifier Label</li>
 * 		<li>Get the Currency</li>
 * 		<li>Get the Epoch Date</li>
 *		<li> Retrieve the Reference Index</li>
 * 		<li>Retrieve the Derived Index</li>
 * 		<li>Calculate the Basis to the given Julian Date</li>
 * 		<li>Calculate the Basis to the given Tenor</li>
 * 		<li>Set the Curve Construction Input Set Parameters</li>
 * 		<li>Retrieve the Calibration Components</li>
 * 		<li>Retrieve the Manifest Measure Map of the given Instrument used to construct the Curve</li>
 * 		<li>Create a LatentState Instance from the Manifest Measure Parallel Shift</li>
 * 		<li>Create a LatentState Instance from the Shift of the Specified Manifest Measure</li>
 * 		<li>Create a LatentState Instance from the Manifest Measure Tweak Parameters</li>
 * 		<li>Create a LatentState Instance from the Quantification Metric Parallel Shift</li>
 * 		<li>Create a LatentState Instance from the Quantification Metric Tweak Parameters</li>
 * 		<li>Retrieve the Manifest Measure Jacobian of the Forward Rate to the given date #1</li>
 * 		<li>Retrieve the Manifest Measure Jacobian of the Forward Rate to the given date #2</li>
 * 		<li>Retrieve the Manifest Measure Jacobian of the Forward Rate to the date implied by the given Tenor</li>
 *  </ul>
 *  
 *  <table style="border:1px solid black;margin-left:auto;margin-right:auto;">
 *		<tr><td><b>Module </b></td> <td><a href = "https://github.com/lakshmiDRIP/DROP/tree/master/ProductCore.md">Product Core Module</a></td></tr>
 *		<tr><td><b>Library</b></td> <td><a href = "https://github.com/lakshmiDRIP/DROP/tree/master/FixedIncomeAnalyticsLibrary.md">Fixed Income Analytics</a></td></tr>
 *		<tr><td><b>Project</b></td> <td><a href = "https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/state/README.md">Latent State Inference and Creation Utilities</a></td></tr>
 *		<tr><td><b>Package</b></td> <td><a href = "https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/state/basis/README.md">Basis State Curve Construction/Estimation</a></td></tr>
 *  </table>
 *
 * @author Lakshmi Krishnamurthy
 */

public abstract class BasisCurve
	implements BasisEstimator, Curve
{

	/**
	 * Basis Latent State
	 */

	public static final String LATENT_STATE_BASIS = "LATENT_STATE_BASIS";

	/**
	 * Basis Latent State Quantification Metric - Discount Factor
	 */

	public static final String QUANTIFICATION_METRIC_FORWARD_RATE = "QUANTIFICATION_METRIC_FORWARD_RATE";

	private boolean _basisOnReference = false;
	private int _epochDate = Integer.MIN_VALUE;
	private ForwardLabel _derivedForwardLabel = null;
	private ForwardLabel _referenceForwardLabel = null;

	protected BasisCurve (
		final int epochDate,
		final ForwardLabel referenceForwardLabel,
		final ForwardLabel derivedForwardLabel,
		final boolean basisOnReference)
		throws Exception
	{
		if (null == (_derivedForwardLabel = derivedForwardLabel) ||
			null == (_referenceForwardLabel = referenceForwardLabel))
		{
			throw new Exception ("BasisCurve Constructor => Invalid Inputs");
		}

		_epochDate = epochDate;
		_basisOnReference = basisOnReference;
	}

	/**
	 * Get the Curve Latent State Identifier Label
	 * 
	 * @return The Curve Latent State Identifier Label
	 */

	@Override public LatentStateLabel label()
	{
		String derivedFQN = _referenceForwardLabel.fullyQualifiedName();

		String referenceFQN = _referenceForwardLabel.fullyQualifiedName();

		return CustomLabel.Standard (
			_basisOnReference ? referenceFQN + "::" + derivedFQN : derivedFQN + "::" + referenceFQN
		);
	}

	/**
	 * Get the Currency
	 * 
	 * @return Currency
	 */

	@Override public String currency()
	{
		return _basisOnReference ? _referenceForwardLabel.currency() : _derivedForwardLabel.currency();
	}

	/**
	 * Get the Epoch Date
	 * 
	 * @return The Epoch Date
	 */

	@Override public JulianDate epoch()
	{
		try {
			return new JulianDate (_epochDate);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	/**
	 * Retrieve the Reference Index
	 * 
	 * @return The Reference Index
	 */

	@Override public ForwardLabel referenceIndex()
	{
		return _referenceForwardLabel;
	}

	/**
	 * Retrieve the Derived Index
	 * 
	 * @return The Derived Index
	 */

	@Override public ForwardLabel derivedIndex()
	{
		return _derivedForwardLabel;
	}

	/**
	 * Calculate the Basis to the given Julian Date
	 * 
	 * @param date Date
	 * 
	 * @return The Basis
	 * 
	 * @throws Exception Thrown if the Basis cannot be calculated
	 */

	@Override public double basis (
		final JulianDate date)
		throws Exception
	{
		if (null == date) {
			throw new Exception ("BasisCurve::basis got null for date");
		}

		return basis (date.julian());
	}

	/**
	 * Calculate the Basis to the given Tenor
	 * 
	 * @param tenor The Tenor
	 * 
	 * @return The Basis
	 * 
	 * @throws Exception Thrown if the Basis cannot be calculated
	 */

	@Override public double basis (
		final String tenor)
		throws Exception
	{
		if (null == tenor || tenor.isEmpty()) {
			throw new Exception ("BasisCurve::basis got bad tenor");
		}

		return basis (epoch().addTenor (tenor));
	}

	/**
	 * Set the Curve Construction Input Set Parameters
	 * 
	 * @param curveConstructionInputSet The Curve Construction Input Set Parameters
	 * 
	 * @return TRUE - Inputs successfully Set
	 */

	@Override public boolean setCCIS (
		final CurveConstructionInputSet curveConstructionInputSet)
	{
		return true;
	}

	/**
	 * Retrieve the Calibration Components
	 * 
	 * @return Array of Calibration Components
	 */

	@Override public CalibratableComponent[] calibComp()
	{
		return null;
	}

	/**
	 * Retrieve the Manifest Measure Map of the given Instrument used to construct the Curve
	 * 
	 * @param instrumentCode The Calibration Instrument's Code whose Manifest Measure Map is sought
	 * 
	 * @return The Manifest Measure Map of the given Instrument used to construct the Curve
	 */

	@Override public CaseInsensitiveTreeMap<Double> manifestMeasure (
		final String instrumentCode)
	{
		return null;
	}

	/**
	 * Create a LatentState Instance from the Manifest Measure Parallel Shift
	 * 
	 * @param manifestMeasure The Specified Manifest Measure
	 * @param shift Parallel shift of the Manifest Measure
	 * 
	 * @return New LatentState Instance corresponding to the Parallel Shifted Manifest Measure
	 */

	@Override public LatentState parallelShiftManifestMeasure (
		final String manifestMeasure,
		final double shift)
	{
		return null;
	}

	/**
	 * Create a LatentState Instance from the Shift of the Specified Manifest Measure
	 * 
	 * @param spanIndex Index into the Span that identifies the Instrument
	 * @param manifestMeasure The Specified Manifest Measure
	 * @param shift Shift of the Manifest Measure
	 * 
	 * @return New LatentState Instance corresponding to the Shift of the Specified Manifest Measure
	 */

	@Override public LatentState shiftManifestMeasure (
		final int spanIndex,
		final String manifestMeasure,
		final double shift)
	{
		return null;
	}

	/**
	 * Create a LatentState Instance from the Manifest Measure Tweak Parameters
	 * 
	 * @param manifestMeasure The Specified Manifest Measure
	 * @param manifestMeasureTweak Manifest Measure Tweak Parameters
	 * 
	 * @return New LatentState Instance corresponding to the Tweaked Manifest Measure
	 */

	@Override public LatentState customTweakManifestMeasure (
		final String manifestMeasure,
		final ManifestMeasureTweak manifestMeasureTweak)
	{
		return null;
	}

	/**
	 * Create a LatentState Instance from the Quantification Metric Parallel Shift
	 * 
	 * @param shift Parallel shift of the Quantification Metric
	 * 
	 * @return New LatentState Instance corresponding to the Parallel Shifted Quantification Metric
	 */

	@Override public LatentState parallelShiftQuantificationMetric (
		final double shift)
	{
		return null;
	}

	/**
	 * Create a LatentState Instance from the Quantification Metric Tweak Parameters
	 * 
	 * @param manifestMeasureTweak Quantification Metric Tweak Parameters
	 * 
	 * @return New LatentState Instance corresponding to the Tweaked Quantification Metric
	 */

	@Override public LatentState customTweakQuantificationMetric (
		final ManifestMeasureTweak manifestMeasureTweak)
	{
		return null;
	}

	/**
	 * Retrieve the Manifest Measure Jacobian of the Forward Rate to the given date #1
	 * 
	 * @param manifestMeasure Manifest Measure
	 * @param date Date
	 * 
	 * @return The Manifest Measure Jacobian of the Forward Rate to the given date
	 */

	public abstract WengertJacobian jackDForwardDManifestMeasure (
		final String manifestMeasure,
		final int date
	);

	/**
	 * Retrieve the Manifest Measure Jacobian of the Forward Rate to the given date #2
	 * 
	 * @param manifestMeasure Manifest Measure
	 * @param date Date
	 * 
	 * @return The Manifest Measure Jacobian of the Forward Rate to the given date
	 */

	public WengertJacobian jackDForwardDManifestMeasure (
		final String manifestMeasure,
		final JulianDate date)
	{
		return null == date ? null : jackDForwardDManifestMeasure (manifestMeasure, date.julian());
	}

	/**
	 * Retrieve the Manifest Measure Jacobian of the Forward Rate to the date implied by the given Tenor
	 * 
	 * @param manifestMeasure Manifest Measure
	 * @param tenor Tenor
	 * 
	 * @return The Manifest Measure Jacobian of the Forward Rate to the date implied by the given Tenor
	 */

	public WengertJacobian jackDForwardDManifestMeasure (
		final String manifestMeasure,
		final String tenor)
	{
		try {
			return null == tenor || tenor.isEmpty() ?
				null : jackDForwardDManifestMeasure (manifestMeasure, epoch().addTenor (tenor));
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}
