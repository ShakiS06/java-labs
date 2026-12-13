package edu.course.lab02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountTest {

    @Test
    void acceptsZeroInitialBalance() {
        BankAccount account = new BankAccount(0);
        assertEquals(0, account.getBalance());
    }

    @Test
    void rejectsNegativeInitialBalance() {
        assertThrows(IllegalArgumentException.class, () -> new BankAccount(-1));
    }

    @Test
    void depositIncreasesBalance() {
        BankAccount account = new BankAccount(100);

        account.deposit(50);

        assertEquals(150, account.getBalance());
    }

    @Test
    void rejectsZeroDeposit() {
        BankAccount account = new BankAccount(100);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));
        assertEquals(100, account.getBalance());
    }

    @Test
    void rejectsNegativeDeposit() {
        BankAccount account = new BankAccount(100);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(-10));
        assertEquals(100, account.getBalance());
    }

    @Test
    void rejectsDepositThatWouldOverflow() {
        BankAccount account = new BankAccount(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(1));
        assertEquals(Integer.MAX_VALUE, account.getBalance());
    }

    @Test
    void withdrawalDecreasesBalance() {
        BankAccount account = new BankAccount(100);

        account.withdraw(30);

        assertEquals(70, account.getBalance());
    }

    @Test
    void allowsWithdrawalOfEntireBalance() {
        BankAccount account = new BankAccount(100);
        account.withdraw(100);
        assertEquals(0, account.getBalance());
    }

    @Test
    void rejectsWithdrawalAboveBalance() {
        BankAccount account = new BankAccount(100);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(101));

        assertEquals(100, account.getBalance());
    }

    @Test
    void rejectsZeroWithdrawal() {
        BankAccount account = new BankAccount(100);
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(0));
        assertEquals(100, account.getBalance());
    }

    @Test
    void rejectsNegativeWithdrawal() {
        BankAccount account = new BankAccount(100);
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-1));
        assertEquals(100, account.getBalance());
    }
}
