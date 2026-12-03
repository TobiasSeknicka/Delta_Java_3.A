package factories;

import accounts.CurrentAccount;
import com.google.inject.Inject;
import generators.AccountNumberGenerator;
import people.Owner;

public class CurrentAccountFactory {

    private final AccountNumberGenerator generator;

    @Inject
    public CurrentAccountFactory(AccountNumberGenerator generator) {
        this.generator = generator;
    }

    public CurrentAccount createAccount(Owner owner, double balance) {
        CurrentAccount currentAccount = new CurrentAccount(owner, balance);
        currentAccount.setAccountNumber(generator.generateAccountNumber());
        return currentAccount;
    }
}
