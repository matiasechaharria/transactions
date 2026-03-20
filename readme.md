🔎 Technical Challenge: Banking Transaction Validator
Context
A modern digital bank needs to process thousands of transactions per second. Each transaction must go through a series of Business Rules before being approved. If a transaction fails any single rule, it must be rejected immediately to save processing power and ensure security.

Requirements
1. Transaction Domain:

Define a Sealed Class named Transaction with common properties: id (String), amount (Double), and account (String).

Implement three specific types of transactions:

Withdrawal: includes an atmId.

Transfer: includes a destination iban.

Purchase: includes a merchant name.

2. Validation Logic:

Create a Strategy Pattern using an interface TransactionValidator.

The interface must have a method validate(t: Transaction): String? that returns an error message if the rule is broken, or null if it passes.

Implement at least three specialized validators:

Amount Limit: Reject Withdrawal if the amount exceeds $500.

Regional Check: Reject Transfer if the iban does not start with a specific country code (e.g., "US").

Security Check: Reject Purchase if the merchant is found in a predefined "Blacklist".

3. The Authorization Engine:

Design a class BankingEngine that receives a list of validators via its constructor (Dependency Injection).

Implement a method authorize(transactions: List<Transaction>): List<String>.

Efficiency Constraint: If a transaction fails one rule, do not process the remaining rules for that specific transaction (Short-Circuit).

Evaluation Criteria (What the interviewer looks for)
SOLID Principles: Especially the Open/Closed Principle (can I add a "TaxRule" without changing the Engine?) and Single Responsibility (each validator does only one thing).

Kotlin Idioms: Proper use of Sealed Classes, filterIsInstance or Smart Casting, and Nullability for error handling.

Architecture: Decoupling the data (Transaction) from the logic (Validator) and the orchestration (Engine).