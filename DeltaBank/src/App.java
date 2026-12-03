import accounts.BankAccount;
import accounts.InterestPoint;
import accounts.StudentAccount;
import accounts.serialization.BankAccountGsonSerializationService;
import accounts.serialization.BankAccountJacksonXmlSerializationService;
import accounts.serialization.BankAccountSerializationService;
import accounts.services.AccountService;
import com.google.inject.Inject;
import creditCards.CreditCard;
import factories.CreditCardFactory;
import factories.OwnerFactory;
import people.Owner;
import transactions.Transaction;
import transfers.AccountTransferService;
import transfers.TransferLoggerService;
import transfers.TransferService;

import java.util.ArrayList;
import java.util.List;

public class App {

    private final TransferLoggerService logger;
    private final TransferService transferService;
    private final AccountTransferService accountTransferService;
    private final AccountService accountService;
    private final OwnerFactory ownerFactory;
    private final CreditCardFactory creditCardFactory;
    private final BankAccountGsonSerializationService gsonSerializationService;
    private final BankAccountJacksonXmlSerializationService jacksonXmlSerializationService;

    @Inject
    public App(TransferLoggerService logger,
               TransferService transferService,
               AccountTransferService accountTransferService,
               AccountService accountService,
               OwnerFactory ownerFactory,
               CreditCardFactory creditCardFactory,
               BankAccountGsonSerializationService gsonSerializationService,
               BankAccountJacksonXmlSerializationService jacksonXmlSerializationService) {
        this.logger = logger;
        this.transferService = transferService;
        this.accountTransferService = accountTransferService;
        this.accountService = accountService;
        this.ownerFactory = ownerFactory;
        this.creditCardFactory = creditCardFactory;
        this.gsonSerializationService = gsonSerializationService;
        this.jacksonXmlSerializationService = jacksonXmlSerializationService;
    }

    public void run() {
        Owner owner = ownerFactory.createOwner("Tobias", "Seknicka");

        BankAccount bankAccount = accountService.createCurrentAccount(owner, 2000);
        BankAccount studentAccount = accountService.createStudentAccount(owner, 100);
        BankAccount savingAccount = accountService.createSavingAccount(owner, 100);
        BankAccount businessAccount = accountService.createBusinessAccount(owner, 1000);
        CreditCard creditCard = creditCardFactory.createCreditCard(owner, 500);

        List<BankAccount> accounts = accountService.getAccounts();

        for (BankAccount account : accounts) {
            if (account instanceof InterestPoint) {
                ((InterestPoint) account).calculateInterest();
            }
        }

        for (BankAccount account : accounts) {
            if (account instanceof StudentAccount) {
                StudentAccount overrideAccount = (StudentAccount) account;
                System.out.println("school: " + overrideAccount.getSchool());
            }
        }

        transferService.withdraw(businessAccount, 50);
        transferService.addToBalance(savingAccount, 1000);

        transferService.addToBalance(bankAccount, 500);
        transferService.withdraw(bankAccount, 500);

        transferService.withdraw(studentAccount, 5000);

        transferService.addToBalance(creditCard, 1000);
        transferService.withdraw(creditCard, 100);

        accountTransferService.transfer(bankAccount, savingAccount, 300);
        accountTransferService.transfer(businessAccount, bankAccount, 100);

        try {
            accountTransferService.transfer(bankAccount, bankAccount, 100);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            accountTransferService.transfer(bankAccount, savingAccount, -50);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            accountTransferService.transfer(bankAccount, savingAccount, 1000000);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }

        businessAccount.setCurrency("EUR");

        System.out.println("current balance: " + bankAccount.getBalance() + " " + bankAccount.getCurrency()
                + " (" + bankAccount.getBalanceConverted() + ")");
        System.out.println("saving balance: " + savingAccount.getBalance() + " " + savingAccount.getCurrency()
                + " (" + savingAccount.getBalanceConverted() + ")");
        System.out.println("business balance: " + businessAccount.getBalance() + " " + businessAccount.getCurrency()
                + " (" + businessAccount.getBalanceConverted() + ")");
        System.out.println("student balance: " + studentAccount.getBalance() + " " + studentAccount.getCurrency()
                + " (" + studentAccount.getBalanceConverted() + ")");
        System.out.println("credit card balance: " + creditCard.getBalance());

        System.out.println("current number: " + bankAccount.getAccountNumber());
        System.out.println("student number: " + studentAccount.getAccountNumber());
        System.out.println("saving number: " + savingAccount.getAccountNumber());
        System.out.println("business number: " + businessAccount.getAccountNumber());

        System.out.println("=== HISTORIE TRANSAKCI ===");
        logger.printAll();

        System.out.println("=== HISTORIE BEZNEHO UCTU ===");
        for (Transaction t : logger.getByAccount(bankAccount.getAccountNumber())) {
            System.out.println(t);
        }

        List<BankAccountSerializationService> serializers = new ArrayList<>();
        serializers.add(gsonSerializationService);
        serializers.add(jacksonXmlSerializationService);

        for (BankAccountSerializationService serializer : serializers) {
            System.out.println("=== " + serializer.getClass().getSimpleName() + " ===");
            System.out.println(serializer.serialize(bankAccount));
            System.out.println(serializer.serializeAll(accounts));
        }
    }
}
