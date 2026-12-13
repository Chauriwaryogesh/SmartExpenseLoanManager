const fs = require('fs');
const path = require('path');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require('@firebase/rules-unit-testing');
const { doc, getDoc, setDoc, updateDoc, deleteDoc } = require('firebase/firestore');

let testEnv;

describe('Smart Expense & Loan Manager Firestore Security Rules', () => {
  before(async () => {
    testEnv = await initializeTestEnvironment({
      projectId: 'smart-finance-rules-test',
      firestore: {
        rules: fs.readFileSync(path.resolve(__dirname, '../firestore.rules'), 'utf8')
      }
    });
  });

  after(async () => {
    await testEnv.cleanup();
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  it('denies all unauthenticated reads and writes', async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore();
    await assertFails(getDoc(doc(anonDb, 'users/alice')));
    await assertFails(setDoc(doc(anonDb, 'users/alice/loans/loan1'), {
      userId: 'alice',
      loanName: 'Personal Loan',
      loanType: 'PERSONAL',
      principalAmountPaise: 100000,
      loanStatus: 'ACTIVE'
    }));
  });

  it('isolates user loans, payments, and expenses across accounts', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore();
    const bobDb = testEnv.authenticatedContext('bob').firestore();

    await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/loans/loan1'), {
      userId: 'alice',
      loanName: 'Home Loan',
      loanType: 'HOME',
      principalAmountPaise: 50000000,
      loanStatus: 'ACTIVE'
    }));

    await assertFails(getDoc(doc(bobDb, 'users/alice/loans/loan1')));
    await assertFails(updateDoc(doc(bobDb, 'users/alice/loans/loan1'), {
      loanStatus: 'CLOSED'
    }));
  });

  it('prevents accidental hard-deletion of loans and enforces immutable auditEvents', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore();

    await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/loans/loan1'), {
      userId: 'alice',
      loanName: 'Car Loan',
      loanType: 'VEHICLE',
      principalAmountPaise: 8000000,
      loanStatus: 'ACTIVE'
    }));

    // Hard delete blocked while account is active
    await assertFails(deleteDoc(doc(aliceDb, 'users/alice/loans/loan1')));

    // Audit events are append-only (create allowed, update denied)
    await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/loans/loan1/auditEvents/ev1'), {
      loanId: 'loan1',
      reason: 'User closed loan after full repayment'
    }));
    await assertFails(updateDoc(doc(aliceDb, 'users/alice/loans/loan1/auditEvents/ev1'), {
      reason: 'Tampered reason'
    }));
  });

  it('permits cascade deletion only when user accountStatus is PENDING_DELETION', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore();

    await assertSucceeds(setDoc(doc(aliceDb, 'users/alice'), {
      userId: 'alice',
      email: 'alice@example.com',
      currency: 'INR',
      timezone: 'Asia/Kolkata',
      accountStatus: 'PENDING_DELETION'
    }));

    await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/loans/loan1'), {
      userId: 'alice',
      loanName: 'Personal Loan',
      loanType: 'PERSONAL',
      principalAmountPaise: 500000,
      loanStatus: 'CLOSED'
    }));

    await assertSucceeds(deleteDoc(doc(aliceDb, 'users/alice/loans/loan1')));
  });
});
