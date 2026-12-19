# DROP Dynamics Kolmogorov Package

<p align="center"><img src="https://github.com/lakshmiDRIP/DROP/blob/master/DRIP_Logo.gif?raw=true" width="100"></p>

DROP Dynamics Kolmogorov Package implements Fokker Planck Kolmogorov Forward/Backward Equations.


## Class Components

 * [***R1FokkerPlanck***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1FokkerPlanck.java)
 <i>R1FokkerPlanck</i> exposes the R<sup>1</sup> Fokker-Planck Probability Density Function Evolution Equation.

 * [***R1FokkerPlanckBrownian***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1FokkerPlanckBrownian.java)
 <i>R1FokkerPlanckBrownian</i> exposes the R<sup>1</sup> Brownian Probability Density Function Evolution Equation.

 * [***R1FokkerPlanckCIR***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1FokkerPlanckCIR.java)
 <i>R1FokkerPlanckCIR</i> exposes the R<sup>1</sup> Cox-Ingersoll-Ross Probability Density Function Evolution Equation.

 * [***R1FokkerPlanckCKLS***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1FokkerPlanckCKLS.java)
 <i>R1FokkerPlanckCKLS</i> exposes the R<sup>1</sup> Chan-Karolyi-Longstaff-Sanders 1992 Probability Density Function Evolution Equation.

 * [***R1FokkerPlanckOrnsteinUhlenbeck***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1FokkerPlanckOrnsteinUhlenbeck.java)
 <i>R1FokkerPlanckOrnsteinUhlenbeck</i> exposes the R<sup>1</sup> Ornstein-Uhlenbeck Probability Density Function Evolution Equation.

 * [***R1ProbabilityDensityFunction***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1ProbabilityDensityFunction.java)
 <i>R1ProbabilityDensityFunction</i> exposes the R<sup>1</sup> Probability Density Function Evaluation Equation.

 * [***R1ProbabilityDensityFunctionCIR***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/R1ProbabilityDensityFunctionCIR.java)
 <i>R1ProbabilityDensityFunctionCIR</i> exposes the R<sup>1</sup> Probability Density Function Evaluation Equation for an Underlying CIR Process.

 * [***RdFokkerPlanck***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/RdFokkerPlanck.java)
 <i>RdFokkerPlanck</i> exposes the R<sup>d</sup> Fokker-Planck Probability Density Function Evolution Equation.

 * [***RdProbabilityDensityFunction***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/RdProbabilityDensityFunction.java)
 <i>RdProbabilityDensityFunction</i> exposes the R<sup>d</sup> Probability Density Function Evaluation Equation.

 * [***RiskenOmegaEstimator***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/RiskenOmegaEstimator.java)
 <i>RiskenOmegaEstimator</i> exposes the Risken Omega Matrix Estimation Function.

 * [***SteadyStateDistribution***](https://github.com/lakshmiDRIP/DROP/tree/master/src/main/java/org/drip/dynamics/kolmogorov/SteadyStateDistribution.java)
 <i>SteadyStateDistribution</i> holds the <i>PopulationCentralMeasures</i> and the Temporal Covariance Distribution Instances.


# References

 * Bogoliubov, N. N., and D. P. Sankevich (1994): N. N. Bogoliubov and Statistical Mechanics <i>Russian Mathematical Surveys</i> <b>49 (5)</b> 19-49

 * Doob, J. L., (1942): The Brownian Movement and Stochastic Equations <i>Annals of Mathematics</i> <b>43 (2)</b> 351-369
 <b>Springer-Verlag</b> Berlin Germany

 * Goerlich, R., M. Li, S. Albert, G. Manfredi, P. A. Hervieux, and C. Genet (2021): Noise and Ergodic Properties of Brownian Motion in an Optical Tweezer: Looking at Regime Crossovers in an Ornstein-Uhlenbeck <i>Process Physical Review E</i> <b>103 (3)</b> 032132

 * Holubec, V., K. Kroy, and S. Steffenoni (2019): Physically Consistent Numerical Solver for Time-dependent Fokker-Planck Equations <i>Physical Review E</i> <b>99 (4)</b> 032117

 * Kadanoff, L. P. (2000): <i>Statistical Physics: Statics, Dynamics, and Re-normalization</i> <b>World Scientific</b>

 * Ottinger, H. C. (1996): <i>Stochastic Processes in Polymeric Fluids</i> <b>Springer-Verlag</b> Berlin-Heidelberg

 * Risken, H. (1989): <i>The Fokker-Planck Equation: Methods of Solution and Applications</i> <b>Springer-Verlag</b> New York NY

 * Wikipedia (2019): Fokker-Planck Equation https://en.wikipedia.org/wiki/Fokker%E2%80%93Planck_equation

 * Wikipedia (2026): Ornstein–Uhlenbeck Process https://en.wikipedia.org/wiki/Ornstein%E2%80%93Uhlenbeck_process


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
