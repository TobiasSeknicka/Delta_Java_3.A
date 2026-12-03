import accounts.*;
import accounts.serialization.*;
import com.google.inject.Guice;
import com.google.inject.Injector;
import creditCards.CreditCard;
import di.BankModule;
import factories.*;
import people.Owner;
import transactions.Transaction;
import transfers.AccountTransferService;
import transfers.TransferLoggerService;
import transfers.TransferService;
import accounts.services.AccountService;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {


        Injector injector = Guice.createInjector(new BankModule());
        App app = injector.getInstance(App.class);
        app.run();

    }
}
