# Transaction notes

## Step 1: @Transactional ignored in the same class

**Main point:** do not call a `@Transactional` method from the same class. Create a new class, put the `@Transactional` method there, and call it from the first class.

Problem:

```java
@Service
public class AccountService {

    public void createSelfInvocationProblem() {
        this.transfer();   // no transaction
    }

    @Transactional
    public void transfer() { ... }
}
```

Fix:

```java
@Service
public class AccountTransferService {

    @Transactional
    public void transfer() { ... }
}

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountTransferService accounttransferService;

    public void fixSelfInvocationWithSeparateBean() {
        transferService.transfer();   // transaction starts
    }
}
```

- Spring starts the transaction in a proxy around the bean.
- `this` skips the proxy, so each `save()` commits alone.
- Problem: Priya 40,000, Amit 50,000. Fix: 50,000 and 50,000.

**Fixed:** the debit is rolled back when the transfer fails.

**New problem:** by default, a checked exception does not roll back.

**Next:** Step 2, `rollbackFor`.

**Interview line:** "A call inside the same class skips the Spring proxy, so `@Transactional` does nothing."