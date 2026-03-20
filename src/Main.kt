

sealed class Transaction(
    val id: String,
    val amount: Double,
    val account: String
){
    abstract fun validate(validators: TransactionValidator): String?
}

class Withdrawal(
    id: String,
    amount: Double,
    account: String,
    private val atmId: String
): Transaction(id, amount, account) {
    override fun validate(validators: TransactionValidator): String? {
        return validators.validate(this)
    }

}
class Transfer(
    id: String,
    amount: Double,
    account: String,
    val destination: String
): Transaction(id, amount, account){
    override fun validate(validators: TransactionValidator): String? {
        return validators.validate(this)
    }

}
class Purchase(
    id: String,
    amount: Double,
    account: String,
    val merchant: String
): Transaction(id,amount,account){
    val blacklist = listOf("Merchant1", "Merchant2", "Merchant3")
    override fun validate(validators: TransactionValidator): String? {
        return validators.validate(this)
    }
}

interface TransactionValidator {
    fun validate(transaction: Transaction): String?
}

class WithdrawalValidator: TransactionValidator {
    override fun validate(transaction: Transaction): String? {
        return when {
            transaction.amount > 500 -> "Amount exceeds limit"
            else -> null
        }
    }
}

class TransferValidator: TransactionValidator{
    override fun validate(transaction: Transaction): String? {
        val t = transaction as Transfer
        return when {
            !t.destination.startsWith("US") -> "Invalid destination"
            else -> null
        }
    }
}
class  PurchaseValidator: TransactionValidator{
    override fun validate(transaction: Transaction): String? {
        val purchase = transaction as Purchase
        return when {
            purchase.merchant in purchase.blacklist -> "Blacklisted merchant"
            else -> null
        }
    }
}

object ValidatorFactory {
    fun getValidator(transaction: Transaction, validators: List<TransactionValidator>): TransactionValidator?{
        val validator = when (transaction){
            is Withdrawal -> WithdrawalValidator()
            is Transfer -> TransferValidator()
            is Purchase -> PurchaseValidator()
        }
        return if (validators.any { it::class == validator::class }) {
            validator
        } else {
            null
        }
    }
}

class AuthorizationEngine(val validators: List<TransactionValidator>) {

    fun authorize(transaction: List<Transaction>): List<String?> {
         return transaction.map {
           val validator = ValidatorFactory.getValidator(it, validators)
            if (validator == null) {
                throw IllegalArgumentException("Missing validator for transaction type ${it::class}")
            }
            val valid = validator.validate(it)
             if (valid==null){
                null
            }else{
                throw IllegalArgumentException("Invalid $valid")
            }
        }
    }

}

fun main(){
    val engine = AuthorizationEngine(
        listOf(
            WithdrawalValidator(),
            TransferValidator(),
            PurchaseValidator()
        ))
    val transactions = listOf(
        Withdrawal("1", 100.0, "123456789", "ATM123456789"),
        Transfer("2", 200.0, "123456789", "US123456789"),
        Purchase("3", 300.0, "123456789", "Merc"),
    )
    val results = engine.authorize(transactions)
    println(results)

}