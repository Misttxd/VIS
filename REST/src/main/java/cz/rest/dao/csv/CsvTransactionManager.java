package cz.rest.dao.csv;

import java.util.Map;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.SmartTransactionObject;

public class CsvTransactionManager extends AbstractPlatformTransactionManager {
    private final CsvStore store;
    private final ThreadLocal<CsvTransaction> current = new ThreadLocal<>();

    private static class CsvTransaction implements SmartTransactionObject {
        private boolean active;
        private boolean rollbackOnly;
        private Map<String, String> snapshot;

        @Override
        public boolean isRollbackOnly() { return rollbackOnly; }
    }

    public CsvTransactionManager(CsvStore store) { this.store = store; }

    @Override
    protected Object doGetTransaction() {
        CsvTransaction transaction = current.get();
        if (transaction == null) transaction = new CsvTransaction();
        return transaction;
    }

    @Override
    protected boolean isExistingTransaction(Object transaction) {
        return ((CsvTransaction) transaction).active;
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {
        store.lock();
        try {
            CsvTransaction csv = (CsvTransaction) transaction;
            csv.snapshot = store.snapshot();
            csv.active = true;
            current.set(csv);
        } catch (RuntimeException error) {
            store.unlock();
            throw error;
        }
    }

    @Override
    protected void doCommit(DefaultTransactionStatus status) {
        // Zápisy už proběhly pod zámkem. Při úspěchu je ponecháme.
    }

    @Override
    protected void doRollback(DefaultTransactionStatus status) {
        store.restore(((CsvTransaction) status.getTransaction()).snapshot);
    }

    @Override
    protected void doSetRollbackOnly(DefaultTransactionStatus status) {
        ((CsvTransaction) status.getTransaction()).rollbackOnly = true;
    }

    @Override
    protected void doCleanupAfterCompletion(Object transaction) {
        current.remove();
        store.unlock();
    }
}
