# DROP Sample Reissuance Package

<p align="center"><img src="https://github.com/lakshmiDRIP/DROP/blob/master/DRIP_Logo.gif?raw=true" width="100"></p>

DROP Sample Re-issuance contains the Optimal Exercise/Bond Re-issuance Calculations.


## Class Components

 * [***AROEnsembleCorrelationAnalysis***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/AROEnsembleCorrelationAnalysis.java)
 <i>AROEnsembleCorrelationAnalysis</i> analyzes the Impact of Yield Curve Weiner Increments the Simulation of an Ensemble of correlated Path of ARO PnL for the specified Bond.

 * [***AROEnsemblePnL***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/AROEnsemblePnL.java)
 <i>AROEnsemblePnL</i> illustrates the Simulation of an Ensemble of correlated Path of ARO PnL for the specified Bond.

 * [***AROEnsembleRegimeAnalysis***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/AROEnsembleRegimeAnalysis.java)
 <i>AROEnsembleRegimeAnalysis</i> analyzes the Impact of Multi-regime Yield Curve Weiner Dynamics of an Ensemble of correlated Path of ARO PnL for the specified Bond.

 * [***AROEOSEnsemblePnL***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/AROEOSEnsemblePnL.java)
 <i>AROEOSEnsemblePnL</i> illustrates the Simulation of an Ensemble of correlated Path of ARO PnL for a Bond with Embedded Option.

 * [***AROPath***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/AROPath.java)
 <i>AROPath</i> illustrates the Simulation of a single-correlated Path of ARO PnL for the specified Bond Issue.

 * [***AROPathEOS***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/AROPathEOS.java)
 <i>AROPathEOS</i> illustrates the Simulation of a single-correlated Path of ARO PnL for the specified Bond Issue with Embedded Call Option.

 * [***DeGuillaumeRebonatoPogudinDatePath***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/DeGuillaumeRebonatoPogudinDatePath.java)
 <i>DeGuillaumeRebonatoPogudinDatePath</i> illustrates the Simulation of a single Path of Tax-exempt, Taxable, and Escrow Yields. The Simulated Yields are Anchored at the Dated Nodes.

 * [***ExercisePeriodMarketYieldPath***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/ExercisePeriodMarketYieldPath.java)
 <i>ExercisePeriodMarketYieldPath</i> illustrates the Simulation of a single-correlated Path of Tax-exempt, Taxable, and Escrow Yields across the Dates in an Exercise Period. The Simulated Yields are Anchored at the Dated Nodes.

 * [***IssueBondMarketPnLEnsemble***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/IssueBondMarketPnLEnsemble.java)
 <i>IssueBondMarketPnLEnsemble</i> illustrates the Simulation of Correlated Ensemble of Tax-exempt and Taxable PnL across the Dates in an Exercise Period. The Simulated PnL's are Anchored at the Dated Nodes.

 * [***IssueBondMarketPnLPath***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/IssueBondMarketPnLPath.java)
 <i>IssueBondMarketPnLPath</i> illustrates the Simulation of a single-correlated Path of Tax-exempt and Taxable PnL across the Dates in an Exercise Period. The Simulated PnL's are Anchored at the Dated Nodes.

 * [***IssueBondNegativeArbitrageEnsemble***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/sample/reissuance/IssueBondNegativeArbitrageEnsemble.java)
 <i>IssueBondNegativeArbitrageEnsemble</i> illustrates the Simulation of Correlated Ensemble of Tax-exempt and Taxable Negative Arbitrage Count across the Dates in an Exercise Period. The Simulated Counts are Anchored at the Dated Nodes.


## References

 * Ang, A., R. C. Green, and Y. Xing (2013): <i>Advance Re-fundings of Municipal Bonds</i> https://www.nber.org/papers/w19459

 * de Guillaume, N., R. Rebonato, and A. Pogudin (2013): The Nature of the Dependence of theMagnitude of the Rates Moves on the Rates Levels: A Universal Relationship <i>Quantitative Finance</i> <b>13 (3)</b> 351-367

 * Orr, P., and D. de la Nuez (2013): <i>The Right and Wrong Models for Evaluating Callable Municipal Bonds</i> <b>eSSRN</b>

 * Rebonato, R. (2003): <i>Term Structure Models: A Review</i> https://dept.math.lsa.umich.edu/~conlon/math623/rebonato_review.pdf

 * Rebonato, R., and S. K. Nawalkha (2011): <i>What Interest Rate Models to Use? Buy Side versus Sell Side</i> <b>eSSRN</b>


## DROP Specifications

 * Main                     => https://lakshmidrip.github.io/DROP/
 * Wiki                     => https://github.com/lakshmiDRIP/DROP/wiki
 * GitHub                   => https://github.com/lakshmiDRIP/DROP
 * Repo Layout Taxonomy     => https://github.com/lakshmiDRIP/DROP/blob/master/Taxonomy.md
 * Javadoc                  => https://lakshmidrip.github.io/DROP/Javadoc/index.html
 * Technical Specifications => https://github.com/lakshmiDRIP/DROP/tree/master/Docs/Internal
 * Release Versions         => https://lakshmidrip.github.io/DROP/version.html
 * Community Credits        => https://lakshmidrip.github.io/DROP/credits.html
 * Issues Catalog           => https://github.com/lakshmiDRIP/DROP/issues
 * JUnit                    => https://lakshmidrip.github.io/DROP/junit/index.html
 * Jacoco                   => https://lakshmidrip.github.io/DROP/jacoco/index.html
