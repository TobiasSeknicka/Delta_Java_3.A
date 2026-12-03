package factories;

import accounts.SavingAccount;
import com.google.inject.Inject;
import generators.AccountNumberGenerator;
import people.Owner;

public class SavingAccountFactory {

    private final AccountNumberGenerator generator;

    @Inject
    public SavingAccountFactory(AccountNumberGenerator generator) {
        this.generator = generator;
    }

    public SavingAccount createAccount(Owner owner, double balance) {
        SavingAccount savingAccount = new SavingAccount(owner, balance);
        savingAccount.setAccountNumber(generator.generateAccountNumber());
        return savingAccount;
    }
}
