package di;

import accounts.BankAccount;
import accounts.BusinessAccount;
import accounts.CurrentAccount;
import accounts.SavingAccount;
import accounts.StudentAccount;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.gson.Gson;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import factories.BusinessAccountFactory;
import factories.CurrentAccountFactory;
import factories.SavingAccountFactory;
import factories.StudentAccountFactory;
import factories.logging.AccountCreator;
import factories.logging.LoggingAccountCreator;
import factories.logging.TimedAccountCreator;
import notifiers.ConsoleNotifier;
import notifiers.Notifier;

public class BankModule extends AbstractModule {

    @Override
    public void configure() {
        bind(Notifier.class).to(ConsoleNotifier.class);
    }

    @Provides
    public Gson gson() {
        return new Gson();
    }

    @Provides
    public XmlMapper xmlMapper() {
        return new XmlMapper();
    }

    @Provides
    public AccountCreator<CurrentAccount> currentAccountCreator(CurrentAccountFactory factory) {
        return decorate(factory::createAccount);
    }

    @Provides
    public AccountCreator<StudentAccount> studentAccountCreator(StudentAccountFactory factory) {
        return decorate(factory::createAccount);
    }

    @Provides
    public AccountCreator<SavingAccount> savingAccountCreator(SavingAccountFactory factory) {
        return decorate(factory::createAccount);
    }

    @Provides
    public AccountCreator<BusinessAccount> businessAccountCreator(BusinessAccountFactory factory) {
        return decorate(factory::createAccount);
    }

    private <T extends BankAccount> AccountCreator<T> decorate(AccountCreator<T> creator) {
        return new LoggingAccountCreator<>(new TimedAccountCreator<>(creator));
    }
}
