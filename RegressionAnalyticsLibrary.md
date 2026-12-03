
# Regression Analytics Library


<p align="center"><img src="https://github.com/lakshmik/DROP/blob/master/DRIP_Logo.gif?raw=true" width="100"></p>

Regression Analytics Library maintains various Variants of Regression Analytics, across different Penalizing Norms.


## Documentation

 |        Document         | Link |
 |-------------------------|------|
 | Technical Specification | [*Latest*](https://github.com/lakshmik/DROP/blob/master/Docs/Internal/RegressionAnalytics/RegressionAnalytics_v8.06.pdf) [*Previous*](https://github.com/lakshmik/DROP/blob/master/Docs/Internal/RegressionAnalytics) |
 | User Guide              |  |
 | API                     | [*Javadoc*](https://lakshmik.github.io/DROP/Javadoc/index.html)|


## Component Projects


## Coverage

 * Gauss-Newton Algorithm
	* Overview
	* Description
	* Notes
	* Convergence Properties
	* Solving Over-determined Systems of Equations
	* Derivation from Newton’s Method
	* Improved Versions
	* Large Scale Optimization
	* Related Algorithms
	* References
 * Trust Region
	* Overview
	* Example
	* References
 * Levenberg-Marquardt Algorithm
	* Overview
	* The Problem
	* The Solution
	* Choice of Damping Parameters
	* Geodesic Acceleration
	* References
 * The Levenberg-Marquardt Algorithm for Non-linear Least Squares Curve Fitting Problems
	* Introduction
	* The Gradient Descent Function
	* The Gauss-Newton Method
	* The Levenberg-Marquardt Method
	* Numerical Implementation
	* Initialization and Update of the LM Coefficient 𝝀 and the Coefficients 𝒄
	* Computation and Rank-1 Update of the Jacobian 𝝏𝒚̂(𝒄)𝝏𝒄
	* Convergence Criteria
	* Regularizing Ill-conditioned Matrix Equations
	* Multiple Minima and Sensitivity to the Initial Guess
	* Error Analysis
	* References
 * Tikhonov Regularization
	* Overview
	* Tikhonov Regularization
		* Generalized Tikhonov Regularization
	* Lavrentiev Regularization
	* Regularization in Hilbert Space
	* Relation to Singular-value Decomposition and Wiener Filter
	* Determination of the Tikhonov Factor
	* Relation to Proabilistic Formulation
	* Bayesian Interpretation
	* References
 * Lasso
	* Overview
	* Basic Form
		* Least Squares
		* Orthonormal Covariates
		* Correlated Covariates
	* General Form
	* Interpretations
		* General Interpretation
		* Making λ Easier to Interpret with an Accuracy-Simplicity Tradeoff
		* Bayesian Interpretation
		* Convex Relatio Interpretation
	* Generalizations
		* Elastic Net
		* Group Lasso
		* Fused Lasso
		* Quasi-norms and Bridge Regression
		* Adaptive Lasso
		* Prior Lasso
	* Computing Lasso Solutions
	* Choice of Regularization Parameter
	* Selected Applications
	* References
 * Regularization Paths for Generalized Linear Models via Coordinate Descent
	* Abstract
	* Introduction
	* Algorithms for the Lasso, Ridge Regression, and Elastic Net
		* Naive Updates
		* Covariance Updates
		* Sparse Updates
		* Weighted Updates
		* Path-wise Coordinate Descent
		* Other Details
	* Regularized Logistic Regression
	* Regularized Multinomial Regression
		* Regularization and Parameter Ambiguity
		* Grouped and Matrix Responses
	* Timings
		* Regression with the Lasso
		* Lasso-logistic Regression
		* Real Data
		* Other Comparisons
	* Selecting the Tuning Parameters
	* Discussions
	* References


## DROP Specifications

 * Main                     => https://lakshmik.github.io/DROP/
 * Wiki                     => https://github.com/lakshmik/DROP/wiki
 * GitHub                   => https://github.com/lakshmik/DROP
 * Repo Layout Taxonomy     => https://lakshmik.github.io/DROP/Taxonomy.md
 * Javadoc                  => https://lakshmik.github.io/DROP/Javadoc/index.html
 * Technical Specifications => https://github.com/lakshmik/DROP/tree/master/Docs/Internal
 * Release Versions         => https://lakshmik.github.io/DROP/version.html
 * Community Credits        => https://lakshmik.github.io/DROP/credits.html
 * Issues Catalog           => https://github.com/lakshmik/DROP/issues
