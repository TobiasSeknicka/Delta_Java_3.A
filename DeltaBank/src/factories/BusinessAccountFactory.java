package factories;

import accounts.BusinessAccount;
import com.google.inject.Inject;
import generators.AccountNumberGenerator;
import people.Owner;

public class BusinessAccountFactory {

    private final AccountNumberGenerator generator;

    @Inject
    public BusinessAccountFactory(AccountNumberGenerator generator) {
        this.generator = generator;
    }

    public BusinessAccount createAccount(Owner owner, double balance) {
        BusinessAccount businessAccount = new BusinessAccount(owner, balance);
        businessAccount.setAccountNumber(generator.generateAccountNumber());
        return businessAccount;
    }
}
